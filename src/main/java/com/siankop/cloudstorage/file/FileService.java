package com.siankop.cloudstorage.file;

import com.siankop.cloudstorage.user.*;
import io.minio.*;
import jakarta.annotation.PostConstruct;
import java.time.*;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class FileService {
    private final StoredFileRepository files;
    private final AppUserRepository users;
    private final MinioClient minio;
    private final String bucket;

    public FileService(
            StoredFileRepository files,
            AppUserRepository users,
            MinioClient minio,
            @Value("${app.storage.bucket}") String bucket) {
        this.files = files;
        this.users = users;
        this.minio = minio;
        this.bucket = bucket;
    }

    @PostConstruct
    void ensureBucket() {
        try {
            boolean exists = minio.bucketExists(
                    BucketExistsArgs.builder().bucket(bucket).build());

            if (!exists) {
                minio.makeBucket(MakeBucketArgs.builder().bucket(bucket).build());
            }
        } catch (Exception exception) {
            throw new IllegalStateException("Could not prepare object storage", exception);
        }
    }

    @Transactional
    public FileResponse upload(MultipartFile upload, String folderPath, String email) {
        if (upload.isEmpty()) {
            throw new IllegalArgumentException("File cannot be empty");
        }

        AppUser owner = getUser(email);
        String originalName = safeFileName(upload.getOriginalFilename());
        String objectKey = owner.getId() + "/" + UUID.randomUUID() + "-" + originalName;
        String contentType = Optional.ofNullable(upload.getContentType())
                .orElse("application/octet-stream");

        try {
            minio.putObject(
                    PutObjectArgs.builder()
                            .bucket(bucket)
                            .object(objectKey)
                            .stream(upload.getInputStream(), upload.getSize(), -1L)
                            .contentType(contentType)
                            .build());
        } catch (Exception exception) {
            throw new IllegalStateException("Could not upload file", exception);
        }

        StoredFile file = new StoredFile();
        file.setOriginalName(originalName);
        file.setContentType(contentType);
        file.setSizeBytes(upload.getSize());
        file.setObjectKey(objectKey);
        file.setFolderPath(normalizeFolder(folderPath));
        file.setOwner(owner);

        return FileResponse.from(files.save(file));
    }

    @Transactional(readOnly = true)
    public List<FileResponse> list(String email) {
        AppUser owner = getUser(email);
        return files.findAllByOwnerIdOrderByCreatedAtDesc(owner.getId())
                .stream()
                .map(FileResponse::from)
                .toList();
    }

    @Cacheable(value = "fileMetadata", key = "#id + ':' + #email")
    @Transactional(readOnly = true)
    public FileResponse metadata(Long id, String email) {
        return FileResponse.from(getOwnedFile(id, email));
    }

    @Transactional(readOnly = true)
    public DownloadPayload downloadOwned(Long id, String email) {
        return download(getOwnedFile(id, email));
    }

    @Transactional
    public ShareResponse createShare(Long id, int hours, String email) {
        if (hours < 1 || hours > 168) {
            throw new IllegalArgumentException("Share time must be between 1 and 168 hours");
        }

        StoredFile file = getOwnedFile(id, email);
        String token = UUID.randomUUID().toString().replace("-", "");
        Instant expiresAt = Instant.now().plus(Duration.ofHours(hours));

        file.setShareToken(token);
        file.setShareExpiresAt(expiresAt);
        files.save(file);

        return new ShareResponse(
                token,
                expiresAt,
                "/api/public/share/" + token);
    }

    @Transactional(readOnly = true)
    public DownloadPayload downloadPublic(String token) {
        StoredFile file = files.findByShareToken(token)
                .orElseThrow(() -> new NoSuchElementException("Share link not found"));

        if (file.getShareExpiresAt() == null
                || file.getShareExpiresAt().isBefore(Instant.now())) {
            throw new IllegalArgumentException("Share link has expired");
        }

        return download(file);
    }

    @CacheEvict(value = "fileMetadata", allEntries = true)
    @Transactional
    public void delete(Long id, String email) {
        StoredFile file = getOwnedFile(id, email);

        try {
            minio.removeObject(
                    RemoveObjectArgs.builder()
                            .bucket(bucket)
                            .object(file.getObjectKey())
                            .build());
        } catch (Exception exception) {
            throw new IllegalStateException("Could not delete stored object", exception);
        }

        files.delete(file);
    }

    private DownloadPayload download(StoredFile file) {
        try (var input = minio.getObject(
                GetObjectArgs.builder()
                        .bucket(bucket)
                        .object(file.getObjectKey())
                        .build())) {

            return new DownloadPayload(
                    input.readAllBytes(),
                    file.getOriginalName(),
                    file.getContentType());
        } catch (Exception exception) {
            throw new IllegalStateException("Could not download file", exception);
        }
    }

    private StoredFile getOwnedFile(Long id, String email) {
        AppUser owner = getUser(email);
        return files.findByIdAndOwnerId(id, owner.getId())
                .orElseThrow(() -> new NoSuchElementException("File not found"));
    }

    private AppUser getUser(String email) {
        return users.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new NoSuchElementException("User not found"));
    }

    private String normalizeFolder(String folderPath) {
        if (folderPath == null || folderPath.isBlank()) {
            return "/";
        }
        return folderPath.startsWith("/") ? folderPath : "/" + folderPath;
    }

    private String safeFileName(String originalName) {
        String value = Optional.ofNullable(originalName).orElse("file");
        value = value.replace("\\", "_").replace("/", "_").replace("..", "_");
        return value.isBlank() ? "file" : value;
    }
}
