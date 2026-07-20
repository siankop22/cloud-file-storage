package com.siankop.cloudstorage.file;

import java.io.Serializable;
import java.time.Instant;

public record FileResponse(
        Long id,
        String name,
        String contentType,
        long sizeBytes,
        String folderPath,
        Instant createdAt) implements Serializable {

    public static FileResponse from(StoredFile file) {
        return new FileResponse(
                file.getId(),
                file.getOriginalName(),
                file.getContentType(),
                file.getSizeBytes(),
                file.getFolderPath(),
                file.getCreatedAt());
    }
}
