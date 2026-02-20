package com.example.demo.service;

import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import com.example.demo.entity.FileMetadata;
import com.example.demo.repository.FileMetadataRepository;
import com.example.demo.security.JwtUtil;
import com.example.demo.repository.UserRepository;
import com.example.demo.entity.User;
import com.example.demo.repository.FileTransferRepository;
import com.example.demo.util.AESUtil;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.exception.UnauthorizedException;
import java.io.File;
import java.io.ByteArrayInputStream;
import java.nio.file.Files;
import javax.crypto.SecretKey;

@Service
public class FileDownloadService {
    private static final String UPLOAD_DIR = "uploads/";

    @Autowired
    private FileMetadataRepository fileMetadataRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private FileTransferRepository fileTransferRepository;

    public ResponseEntity<?> downloadFile(String filename, String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new UnauthorizedException("Missing or invalid Authorization header");
        }
        String token = authHeader.substring(7);
        String username;
        try {
            username = jwtUtil.extractUsername(token);
        } catch (Exception e) {
            throw new UnauthorizedException("Invalid token");
        }
        FileMetadata metadata = fileMetadataRepository.findByFilename(filename);
        if (metadata == null) {
            throw new ResourceNotFoundException("File not found");
        }
        boolean isOwner = metadata.getOwner().equals(username);
        boolean isRecipient = false;
        User user = userRepository.findByUsername(username);
        if (user != null) {
            isRecipient = fileTransferRepository.findByRecipient(user).stream().anyMatch(t -> t.getFilename().equals(filename));
        }
        if (!isOwner && !isRecipient) {
            throw new UnauthorizedException("You do not have access to this file");
        }
        String role = (user != null) ? user.getRole() : "USER";
        if ("USER".equalsIgnoreCase(role) && metadata.getSize() != null && metadata.getSize() > 10 * 1024 * 1024) {
            throw new UnauthorizedException("File size exceeds USER download limit");
        }
        if ("ADMIN".equalsIgnoreCase(role)) {
            return ResponseEntity.ok(metadata);
        }
        File file = new File(metadata.getPath());
        if (!file.exists()) {
            throw new ResourceNotFoundException("File not found on disk");
        }
        try {
            String encryptedData = Files.readString(file.toPath());
            SecretKey aesKey = AESUtil.decodeKey(metadata.getEncryptedKey());
            byte[] iv = java.util.Base64.getDecoder().decode(metadata.getIv());
            byte[] decrypted = AESUtil.decrypt(encryptedData, aesKey, iv);
            InputStreamResource resource = new InputStreamResource(new ByteArrayInputStream(decrypted));
            String downloadName = metadata.getOriginalFilename() != null ? metadata.getOriginalFilename() : filename;
            return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + downloadName + "\"")
                .contentLength(decrypted.length)
                .body(resource);
        } catch (Exception e) {
            throw new RuntimeException("Decryption failed: " + e.getMessage(), e);
        }
    }

    public ResponseEntity<?> viewFile(String filename, String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new UnauthorizedException("Missing or invalid Authorization header");
        }
        String token = authHeader.substring(7);
        String username;
        try {
            username = jwtUtil.extractUsername(token);
        } catch (Exception e) {
            throw new UnauthorizedException("Invalid token");
        }
        FileMetadata metadata = fileMetadataRepository.findByFilename(filename);
        if (metadata == null) {
            throw new ResourceNotFoundException("File not found");
        }
        boolean isOwner = metadata.getOwner().equals(username);
        boolean isRecipient = false;
        User user = userRepository.findByUsername(username);
        if (user != null) {
            isRecipient = fileTransferRepository.findByRecipient(user).stream().anyMatch(t -> t.getFilename().equals(filename));
        }
        if (!isOwner && !isRecipient) {
            throw new UnauthorizedException("You do not have access to view this file");
        }
        File file = new File(metadata.getPath());
        if (!file.exists()) {
            throw new ResourceNotFoundException("File not found on disk");
        }
        try {
            String encryptedData = Files.readString(file.toPath());
            SecretKey aesKey = AESUtil.decodeKey(metadata.getEncryptedKey());
            byte[] iv = java.util.Base64.getDecoder().decode(metadata.getIv());
            byte[] decrypted = AESUtil.decrypt(encryptedData, aesKey, iv);
            InputStreamResource resource = new InputStreamResource(new ByteArrayInputStream(decrypted));
            String contentType = metadata.getType() != null ? metadata.getType() : "application/octet-stream";
            return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + (metadata.getOriginalFilename() != null ? metadata.getOriginalFilename() : filename) + "\"")
                .contentType(org.springframework.http.MediaType.parseMediaType(contentType))
                .contentLength(decrypted.length)
                .body(resource);
        } catch (Exception e) {
            throw new RuntimeException("Decryption failed: " + e.getMessage(), e);
        }
    }
}
