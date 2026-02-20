package com.example.demo.service;

import com.example.demo.entity.FileShareToken;
import com.example.demo.repository.FileShareTokenRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.exception.UnauthorizedException;

@Service
public class FileShareTokenService {
    @Autowired
    private FileShareTokenRepository tokenRepository;

    @Autowired
    private com.example.demo.repository.FileMetadataRepository fileMetadataRepository;
    @Autowired
    private com.example.demo.repository.UserRepository userRepository;

    public FileShareToken createToken(Long fileId, Long sharedWithUserId, int minutesValid) {
        FileShareToken token = new FileShareToken();
        token.setToken(UUID.randomUUID().toString());
        token.setFileId(fileId);
        token.setSharedWithUserId(sharedWithUserId);
        token.setExpiryTime(LocalDateTime.now().plusMinutes(minutesValid > 0 ? minutesValid : 1440));
        token.setUsed(false);
        return tokenRepository.save(token);
    }

    public org.springframework.http.ResponseEntity<?> downloadWithToken(String tokenValue) {
        var tokenOpt = tokenRepository.findByToken(tokenValue);
        if (tokenOpt.isEmpty()) {
            throw new UnauthorizedException("Token not found");
        }
        var shareToken = tokenOpt.get();
        if (shareToken.getExpiryTime().isBefore(java.time.LocalDateTime.now())) {
            throw new UnauthorizedException("Token expired");
        }
        com.example.demo.entity.FileMetadata file = fileMetadataRepository.findById(shareToken.getFileId()).orElse(null);
        if (file == null) {
            throw new ResourceNotFoundException("File not found");
        }
        java.io.File diskFile = new java.io.File(file.getPath());
        if (!diskFile.exists()) {
            throw new ResourceNotFoundException("File not found on disk");
        }
        try {
            String encryptedData = java.nio.file.Files.readString(diskFile.toPath());
            javax.crypto.SecretKey aesKey = com.example.demo.util.AESUtil.decodeKey(file.getEncryptedKey());
            byte[] iv = java.util.Base64.getDecoder().decode(file.getIv());
            byte[] decrypted = com.example.demo.util.AESUtil.decrypt(encryptedData, aesKey, iv);
            org.springframework.core.io.InputStreamResource resource = new org.springframework.core.io.InputStreamResource(new java.io.ByteArrayInputStream(decrypted));
            String downloadName = file.getOriginalFilename() != null ? file.getOriginalFilename() : file.getFilename();
            shareToken.setUsed(true);
            tokenRepository.save(shareToken);
            return org.springframework.http.ResponseEntity.ok()
                .header(org.springframework.http.HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + downloadName + "\"")
                .contentLength(decrypted.length)
                .body(resource);
        } catch (Exception e) {
            throw new RuntimeException("Decryption failed: " + e.getMessage(), e);
        }
    }

    public org.springframework.http.ResponseEntity<?> generateShareToken(String filename, String recipientUsername, Integer minutes, String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new UnauthorizedException("Missing or invalid Authorization header");
        }
        String token = authHeader.substring(7);
        String senderUsername;
        try {
            senderUsername = com.example.demo.security.SpringContext.getBean(com.example.demo.security.JwtUtil.class).extractUsername(token);
        } catch (Exception e) {
            throw new UnauthorizedException("Invalid token");
        }
        var file = fileMetadataRepository.findByFilename(filename);
        if (file == null) {
            throw new ResourceNotFoundException("File not found");
        }
        if (!file.getOwner().equals(senderUsername)) {
            throw new UnauthorizedException("You do not own this file");
        }
        com.example.demo.entity.User recipient = userRepository.findByUsernameIgnoreCase(recipientUsername);
        if (recipient == null) {
            throw new ResourceNotFoundException("Recipient user not found");
        }
        int expiryMinutes = (minutes != null && minutes > 0) ? minutes : 1440;
        FileShareToken shareToken = new FileShareToken();
        shareToken.setToken(UUID.randomUUID().toString());
        shareToken.setFileId(file.getId());
        shareToken.setSharedWithUserId(recipient.getId());
        shareToken.setExpiryTime(LocalDateTime.now().plusMinutes(expiryMinutes));
        shareToken.setUsed(false);
        tokenRepository.save(shareToken);
        return org.springframework.http.ResponseEntity.ok(java.util.Map.of(
            "token", shareToken.getToken(),
            "expiresAt", shareToken.getExpiryTime().toString()
        ));
    }

    public Optional<FileShareToken> validateToken(String tokenValue) {
        Optional<FileShareToken> tokenOpt = tokenRepository.findByToken(tokenValue);
        if (tokenOpt.isPresent()) {
            FileShareToken token = tokenOpt.get();
            if (!token.isUsed() && token.getExpiryTime().isAfter(LocalDateTime.now())) {
                return Optional.of(token);
            }
        }
        return Optional.empty();
    }

    public void markTokenUsed(FileShareToken token) {
        token.setUsed(true);
        tokenRepository.save(token);
    }
}
