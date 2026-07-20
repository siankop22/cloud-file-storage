package com.siankop.cloudstorage.file;

import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StoredFileRepository extends JpaRepository<StoredFile, Long> {
    List<StoredFile> findAllByOwnerIdOrderByCreatedAtDesc(Long ownerId);
    Optional<StoredFile> findByIdAndOwnerId(Long id, Long ownerId);
    Optional<StoredFile> findByShareToken(String shareToken);
}
