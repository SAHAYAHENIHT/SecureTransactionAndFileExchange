package com.example.demo.controller;

import com.example.demo.entity.FileMetadata;
import com.example.demo.entity.FileTransfer;
import com.example.demo.entity.User;
import com.example.demo.repository.FileMetadataRepository;
import com.example.demo.repository.FileTransferRepository;
import com.example.demo.repository.DownloadRequestRepository;
import com.example.demo.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.example.demo.service.FileService;
import java.io.File;
import java.io.FileOutputStream;
import java.nio.file.Files;
import javax.crypto.SecretKey;
import com.example.demo.util.AESUtil;
import java.util.Date;
import java.security.MessageDigest;
import com.example.demo.service.FileShareTokenService;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/files")
public class FileController {
    /**
     * Generate a share token for a file and recipient (POST)
     */
    @PostMapping("/generate-share-token")
    public ResponseEntity<?> generateShareToken(@RequestParam("filename") String filename,
                                                @RequestParam("recipient") String recipientUsername,
                                                @RequestHeader(value = "Authorization", required = false) String authHeader) {
        return fileService.generateShareToken(filename, recipientUsername, authHeader);
    }
    // ...existing code...

    /**
     * Download a file as owner (unlimited access)
     */
    @GetMapping("/download-owner")
    public ResponseEntity<?> downloadAsOwner(@RequestParam("filename") String filename,
                                             @RequestHeader(value = "Authorization", required = false) String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Missing or invalid Authorization header");
        }
        String token = authHeader.substring(7);
        String username = com.example.demo.security.SpringContext.getBean(com.example.demo.security.JwtUtil.class).extractUsername(token);
        return fileService.downloadAsOwner(filename, username);
    }

    @GetMapping("/all")
    public ResponseEntity<?> getAllFiles(@RequestHeader(value = "Authorization", required = false) String authHeader) {
        // Optionally restrict to admin, or allow all for demo
        return fileService.getAllFiles();
    }

    @PostMapping("/respond-download-request")
    public ResponseEntity<?> respondDownloadRequest(@RequestParam("requestId") Long requestId,
                                                   @RequestParam("approve") boolean approve,
                                                   @RequestParam(value = "minutes", defaultValue = "10") int minutes,
                                                   @RequestHeader(value = "Authorization", required = false) String authHeader) {
        return fileService.respondDownloadRequest(requestId, approve, minutes, authHeader);
    }


    // ...existing code...
        /**
         * Get files shared with the user (as recipient)
         */

    /**
     * Get files shared with the user (as recipient, not owner)
     */
    // ...existing code...
    private static final String UPLOAD_DIR = System.getProperty("user.dir") + "/uploads/";

    private final FileMetadataRepository fileMetadataRepository;
    private final UserRepository userRepository;
    private final FileTransferRepository fileTransferRepository;
    private final DownloadRequestRepository downloadRequestRepository;
    private final FileShareTokenService fileShareTokenService;
    private final FileService fileService;

    // ...existing code...
    public FileController(FileMetadataRepository fileMetadataRepository, UserRepository userRepository, FileTransferRepository fileTransferRepository, DownloadRequestRepository downloadRequestRepository, FileShareTokenService fileShareTokenService, FileService fileService) {
        this.fileMetadataRepository = fileMetadataRepository;
        this.userRepository = userRepository;
        this.fileTransferRepository = fileTransferRepository;
        this.downloadRequestRepository = downloadRequestRepository;
        this.fileShareTokenService = fileShareTokenService;
        this.fileService = fileService;
    }

    @PostMapping("/upload")
    public ResponseEntity<?> uploadFile(@RequestParam("file") MultipartFile file, @RequestParam(value = "owner", required = false) String owner, @RequestHeader(value = "Authorization", required = false) String authHeader) {
        try {
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                String token = authHeader.substring(7);
                try {
                    owner = com.example.demo.security.SpringContext.getBean(com.example.demo.security.JwtUtil.class).extractUsername(token);
                } catch (Exception e) {
                    return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid token");
                }
            } else {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Missing Authorization header");
            }
            String result = fileService.uploadFile(file, owner);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("File upload failed: " + e.getMessage());
        }
    }

        @PostMapping("/request-download")
        public ResponseEntity<?> requestDownload(@RequestParam("filename") String filename,
                                                 @RequestHeader(value = "Authorization", required = false) String authHeader) {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Missing or invalid Authorization header");
            }
            String token = authHeader.substring(7);
            String requesterUsername = com.example.demo.security.SpringContext.getBean(com.example.demo.security.JwtUtil.class).extractUsername(token);
            return fileService.requestDownload(filename, requesterUsername);
        }
    /**
     * Send an already uploaded file to another user (creates a copy for recipient)
     */
    @PostMapping("/send-uploaded")
    public ResponseEntity<?> sendUploadedFile(@RequestParam("filename") String filename,
                                              @RequestParam("recipient") String recipient,
                                              @RequestHeader(value = "Authorization", required = false) String authHeader) {
        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Missing or invalid Authorization header");
            }
            String token = authHeader.substring(7);
            String sender = com.example.demo.security.SpringContext.getBean(com.example.demo.security.JwtUtil.class).extractUsername(token);
            String result = fileService.sendUploadedFile(filename, sender, recipient);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to send file: " + e.getMessage());
        }
    }

    @GetMapping("/my-files")
    public ResponseEntity<?> getMyFiles(@RequestParam("username") String username) {
        return fileService.getMyFiles(username);
    }
}
