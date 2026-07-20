package com.siankop.cloudstorage.file;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.Principal;
import java.util.List;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
public class FileController {
    private final FileService service;

    public FileController(FileService service) {
        this.service = service;
    }

    @PostMapping(value = "/api/files", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    ResponseEntity<FileResponse> upload(
            @RequestPart("file") MultipartFile file,
            @RequestParam(defaultValue = "/") String folderPath,
            Principal principal) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.upload(file, folderPath, principal.getName()));
    }

    @GetMapping("/api/files")
    List<FileResponse> list(Principal principal) {
        return service.list(principal.getName());
    }

    @GetMapping("/api/files/{id}/metadata")
    FileResponse metadata(@PathVariable Long id, Principal principal) {
        return service.metadata(id, principal.getName());
    }

    @GetMapping("/api/files/{id}/download")
    ResponseEntity<byte[]> download(@PathVariable Long id, Principal principal) {
        return response(service.downloadOwned(id, principal.getName()));
    }

    @PostMapping("/api/files/{id}/share")
    ShareResponse share(
            @PathVariable Long id,
            @RequestParam(defaultValue = "24") int hours,
            Principal principal) {

        return service.createShare(id, hours, principal.getName());
    }

    @DeleteMapping("/api/files/{id}")
    ResponseEntity<Void> delete(@PathVariable Long id, Principal principal) {
        service.delete(id, principal.getName());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/api/public/share/{token}")
    ResponseEntity<byte[]> publicDownload(@PathVariable String token) {
        return response(service.downloadPublic(token));
    }

    private ResponseEntity<byte[]> response(DownloadPayload payload) {
        String encoded = URLEncoder.encode(
                payload.fileName(),
                StandardCharsets.UTF_8).replace("+", "%20");

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(payload.contentType()))
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename*=UTF-8''" + encoded)
                .body(payload.bytes());
    }
}
