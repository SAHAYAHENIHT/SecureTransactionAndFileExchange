package com.example.demo.repository;

import com.example.demo.entity.FileShareToken;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface FileShareTokenRepository extends JpaRepository<FileShareToken, Long> {
    Optional<FileShareToken> findByToken(String token);
    java.util.List<FileShareToken> findByFileIdAndSharedWithUserId(Long fileId, Long sharedWithUserId);
}
