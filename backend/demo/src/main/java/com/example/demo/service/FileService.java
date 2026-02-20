package com.example.demo.service;

import com.example.demo.entity.FileTransfer;
import com.example.demo.entity.User;
import com.example.demo.entity.DownloadRequest;

import com.example.demo.repository.DownloadRequestRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.FileTransferRepository;
    

import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpHeaders;
import com.example.demo.entity.FileMetadata;
import com.example.demo.util.AESUtil;
import javax.crypto.SecretKey;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.util.Base64;
    


import org.springframework.stereotype.Service;

import com.example.demo.entity.FileMetadata;
import com.example.demo.repository.FileMetadataRepository;
import com.example.demo.util.AESUtil;
import org.springframework.web.multipart.MultipartFile;
import javax.crypto.SecretKey;
import java.io.File;
import java.io.FileOutputStream;
import java.security.MessageDigest;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.Date;

@Service
public class FileService {
    private static final String UPLOAD_DIR = System.getProperty("user.dir") + "/uploads/";

    @Autowired
    private FileMetadataRepository fileMetadataRepository;

    public String uploadFile(MultipartFile file, String owner) throws Exception {
        if (file.isEmpty()) {
            throw new Exception("No file selected");
        }
        if (file.getSize() > 5 * 1024 * 1024) { // 5MB limit
            throw new Exception("File too large");
        }
        // Encrypt file name (use SHA-256 hash of original name + timestamp for uniqueness)
        String originalName = file.getOriginalFilename();
        String timeSuffix = String.valueOf(System.currentTimeMillis());
        String toHash = originalName + "_" + timeSuffix;
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] nameHash = digest.digest(toHash.getBytes());
        StringBuilder sb = new StringBuilder();
        for (byte b : nameHash) sb.append(String.format("%02x", b));
        String encryptedFileName = sb.toString();
        File dest = new File(UPLOAD_DIR + encryptedFileName);
        dest.getParentFile().mkdirs();

        // Encrypt file content
        byte[] fileBytes = file.getBytes();
        SecretKey aesKey = AESUtil.generateKey();
        byte[] iv = AESUtil.generateIV();
        String encryptedData = AESUtil.encrypt(fileBytes, aesKey, iv);

        // Save encrypted file (as base64 string)
        try (FileOutputStream fos = new FileOutputStream(dest)) {
            fos.write(encryptedData.getBytes());
        }

        // Compute SHA-256 hash of original file content for integrity
        byte[] fileHashBytes = MessageDigest.getInstance("SHA-256").digest(fileBytes);
        StringBuilder hashSb = new StringBuilder();
        for (byte b : fileHashBytes) hashSb.append(String.format("%02x", b));
        String fileHashHex = hashSb.toString();

        // Encrypt AES key with a master key (for demo, just base64 encode)
        String encodedKey = AESUtil.encodeKey(aesKey);
        String encodedIV = java.util.Base64.getEncoder().encodeToString(iv);

        // Save metadata (store encrypted file name and path)
        FileMetadata meta = new FileMetadata();
        meta.setFilename(encryptedFileName); // store encrypted name
        meta.setOriginalFilename(originalName); // store original name
        meta.setSize((long) encryptedData.length());
        meta.setType(file.getContentType());
        meta.setPath(UPLOAD_DIR + encryptedFileName); // store encrypted path
        meta.setOwner(owner);
        meta.setUploadDate(new Date());
        meta.setEncryptedKey(encodedKey);
        meta.setIv(encodedIV);
        meta.setFileHash(fileHashHex); // store file hash for integrity check
        fileMetadataRepository.save(meta);
        return "File uploaded and encrypted successfully. Original name: " + originalName;
    }


public ResponseEntity<?> downloadAsOwner(String filename, String username) {
        FileMetadata file = fileMetadataRepository.findByFilename(filename);
        if (file == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("File not found");
        }
        try {
            // Read encrypted file
            java.nio.file.Path filePath = Paths.get(file.getPath());
            byte[] encryptedBytes = Files.readAllBytes(filePath);
            String encryptedData = new String(encryptedBytes);

            // Decrypt file content
            SecretKey aesKey = AESUtil.decodeKey(file.getEncryptedKey());
            byte[] iv = Base64.getDecoder().decode(file.getIv());
            byte[] decryptedBytes = AESUtil.decrypt(encryptedData, aesKey, iv);

            // Compute SHA-256 hash of decrypted content
            byte[] hashBytes = MessageDigest.getInstance("SHA-256").digest(decryptedBytes);
            StringBuilder hashSb = new StringBuilder();
            for (byte b : hashBytes) hashSb.append(String.format("%02x", b));
            String computedHash = hashSb.toString();

            // Compare with stored hash
            if (!computedHash.equalsIgnoreCase(file.getFileHash())) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body("File integrity check failed: possible tampering detected.");
            }

            // Return file as download (as byte array)
            HttpHeaders headers = new HttpHeaders();
            headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + file.getOriginalFilename() + "\"");
            headers.add(HttpHeaders.CONTENT_TYPE, file.getType());
            return ResponseEntity.ok()
                    .headers(headers)
                    .body(decryptedBytes);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Download failed: " + e.getMessage());
        }
    }

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private FileTransferRepository fileTransferRepository;
    public String sendUploadedFile(String filename, String sender, String recipient) throws Exception {
        FileMetadata original = fileMetadataRepository.findByFilename(filename);
        if (original == null || !original.getOwner().equals(sender)) {
            throw new Exception("You do not own this file");
        }
        User senderUser = userRepository.findByUsername(sender);
        User recipientUser = userRepository.findByUsername(recipient);
        if (senderUser == null) {
            throw new Exception("Sender user not found: " + sender);
        }
        if (recipientUser == null) {
            throw new Exception("Recipient user not found: " + recipient);
        }
        FileTransfer transfer = new FileTransfer();
        transfer.setSender(senderUser);
        transfer.setRecipient(recipientUser);
        transfer.setFilename(original.getFilename());
        transfer.setTransferDate(new Date());
        fileTransferRepository.save(transfer);
        return "File sent to " + recipient;
    }

    public ResponseEntity<?> getAllFiles() {
        var files = fileMetadataRepository.findAll();
        java.util.List<java.util.Map<String, Object>> result = new java.util.ArrayList<>();
        for (var file : files) {
            java.util.Map<String, Object> map = new java.util.HashMap<>();
            map.put("id", file.getId());
            map.put("filename", file.getFilename());
            map.put("originalFilename", file.getOriginalFilename());
            map.put("owner", file.getOwner());
            map.put("uploadDate", file.getUploadDate());
            map.put("size", file.getSize());
            result.add(map);
        }
        return ResponseEntity.ok(result);
    }

    public ResponseEntity<?> getMyFiles(String username) {
        var user = userRepository.findByUsername(username);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found");
        }
        var files = fileMetadataRepository.findByOwner(username);
        return ResponseEntity.ok(files);
    }

    

    public ResponseEntity<?> requestDownload(String filename, String requesterUsername) {
        FileMetadata file = fileMetadataRepository.findByFilename(filename);
        if (file == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("File not found");
        }
        if (file.getOwner().equals(requesterUsername)) {
            return ResponseEntity.badRequest().body("You already own this file");
        }
        User requester = userRepository.findByUsername(requesterUsername);
        User owner = userRepository.findByUsername(file.getOwner());
        if (requester == null || owner == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found");
        }
        // Check if a pending request already exists
        var existing = downloadRequestRepository.findByFileAndRequester(file, requester);
        if (existing != null && !existing.isEmpty() && existing.get(0).getStatus() == com.example.demo.entity.DownloadRequest.Status.PENDING) {
            return ResponseEntity.badRequest().body("A pending request already exists");
        }
        // Create new request
        DownloadRequest req = new DownloadRequest();
        req.setFile(file);
        req.setRequester(requester);
        req.setOwner(owner);
        req.setStatus(com.example.demo.entity.DownloadRequest.Status.PENDING);
        req.setRequestDate(new Date());
        downloadRequestRepository.save(req);
        return ResponseEntity.ok("Download request submitted to owner");
    }

        public ResponseEntity<?> generateShareToken(String filename, String recipientUsername, String authHeader) {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Missing or invalid Authorization header");
            }
            String token = authHeader.substring(7);
            String senderUsername;
            try {
                senderUsername = com.example.demo.security.SpringContext.getBean(com.example.demo.security.JwtUtil.class).extractUsername(token);
            } catch (Exception e) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid token");
            }
            FileMetadata file = fileMetadataRepository.findByFilename(filename);
            if (file == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("File not found");
            }
            if (!file.getOwner().equals(senderUsername)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body("You do not own this file");
            }
            User recipient = userRepository.findByUsername(recipientUsername);
            if (recipient == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Recipient user not found");
            }
            var shareToken = fileShareTokenService.createToken(file.getId(), recipient.getId(), 1);
            return ResponseEntity.ok(java.util.Map.of(
                "token", shareToken.getToken(),
                "expiresAt", shareToken.getExpiryTime().toString()
            ));
        }

    @Autowired
    private DownloadRequestRepository downloadRequestRepository;
    @Autowired
    private FileShareTokenService fileShareTokenService;
    public ResponseEntity<?> respondDownloadRequest(Long requestId, boolean approve, int minutes, String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Missing or invalid Authorization header");
        }
        String token = authHeader.substring(7);
        String ownerUsername = com.example.demo.security.SpringContext.getBean(com.example.demo.security.JwtUtil.class).extractUsername(token);
        var reqOpt = downloadRequestRepository.findById(requestId);
        if (reqOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Request not found");
        }
        var req = reqOpt.get();
        if (!req.getOwner().getUsername().equals(ownerUsername)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("You are not the owner for this request");
        }
        if (req.getStatus() != com.example.demo.entity.DownloadRequest.Status.PENDING) {
            return ResponseEntity.badRequest().body("Request already processed");
        }
        req.setResponseDate(new java.util.Date());
        if (approve) {
            req.setStatus(com.example.demo.entity.DownloadRequest.Status.APPROVED);
            var shareToken = fileShareTokenService.createToken(req.getFile().getId(), req.getRequester().getId(), minutes);
            downloadRequestRepository.save(req);
            return ResponseEntity.ok(java.util.Map.of(
                "message", "Request approved",
                "token", shareToken.getToken(),
                "expiresAt", shareToken.getExpiryTime().toString()
            ));
        } else {
            req.setStatus(com.example.demo.entity.DownloadRequest.Status.REJECTED);
            downloadRequestRepository.save(req);
            return ResponseEntity.ok(java.util.Map.of(
                "message", "Request rejected"
            ));
        }
    }
}