package com.example.demo.service;

import com.example.demo.entity.DownloadRequest;
import com.example.demo.entity.User;
import com.example.demo.exception.*;
import com.example.demo.entity.FileMetadata;
import com.example.demo.repository.DownloadRequestRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.FileShareTokenRepository;
import com.example.demo.repository.FileMetadataRepository;
import com.example.demo.service.FileShareTokenService;
import com.example.demo.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import java.util.*;


@Service
public class DownloadRequestService {
    @Autowired
    private DownloadRequestRepository downloadRequestRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private FileShareTokenRepository fileShareTokenRepository;
    @Autowired
    private FileMetadataRepository fileMetadataRepository;
    @Autowired
    private FileShareTokenService fileShareTokenService;
    @Autowired
    private JwtUtil jwtUtil;

    public ResponseEntity<?> getDownloadRequests(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new UnauthorizedException("Missing or invalid Authorization header");
        }
        String token = authHeader.substring(7);
        String ownerUsername = jwtUtil.extractUsername(token);
        User owner = userRepository.findByUsername(ownerUsername);
        if (owner == null) {
            throw new ResourceNotFoundException("Owner not found");
        }
        var pending = downloadRequestRepository.findByOwnerAndStatus(owner, DownloadRequest.Status.PENDING);
        List<Map<String, Object>> result = new ArrayList<>();
        for (var req : pending) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", req.getId());
            map.put("filename", req.getFile().getFilename());
            map.put("originalFilename", req.getFile().getOriginalFilename());
            map.put("requester", req.getRequester().getUsername());
            map.put("requestDate", req.getRequestDate());
            result.add(map);
        }
        return ResponseEntity.ok(result);
    }

    public ResponseEntity<?> getMyDownloadRequests(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new UnauthorizedException("Missing or invalid Authorization header");
        }
        String token = authHeader.substring(7);
        String username = jwtUtil.extractUsername(token);
        User requester = userRepository.findByUsername(username);
        if (requester == null) {
            throw new ResourceNotFoundException("User not found");
        }
        var requests = downloadRequestRepository.findByRequester(requester);
        List<Map<String, Object>> result = new ArrayList<>();
        for (var req : requests) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", req.getId());
            map.put("filename", req.getFile().getFilename());
            map.put("originalFilename", req.getFile().getOriginalFilename());
            map.put("owner", req.getOwner().getUsername());
            map.put("status", req.getStatus().toString());
            if (req.getStatus() == DownloadRequest.Status.APPROVED) {
                var tokens = fileShareTokenRepository.findByFileIdAndSharedWithUserId(req.getFile().getId(), requester.getId());
                if (!tokens.isEmpty()) {
                    var validToken = tokens.stream().filter(t -> !t.isUsed() && t.getExpiryTime().isAfter(java.time.LocalDateTime.now())).findFirst();
                    validToken.ifPresent(tokenObj -> map.put("token", tokenObj.getToken()));
                }
            }
            result.add(map);
        }
        return ResponseEntity.ok(result);
    }

    public ResponseEntity<?> requestDownload(String filename, String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new UnauthorizedException("Missing or invalid Authorization header");
        }
        String token = authHeader.substring(7);
        String requesterUsername = jwtUtil.extractUsername(token);
        FileMetadata file = fileMetadataRepository.findByFilename(filename);
        if (file == null) {
            throw new ResourceNotFoundException("File not found");
        }
        if (file.getOwner().equals(requesterUsername)) {
            throw new UnauthorizedException("You already own this file");
        }
        User requester = userRepository.findByUsername(requesterUsername);
        User owner = userRepository.findByUsername(file.getOwner());
        if (requester == null || owner == null) {
            throw new ResourceNotFoundException("User not found");
        }
        var existing = downloadRequestRepository.findByFileAndRequester(file, requester);
        if (!existing.isEmpty() && existing.get(0).getStatus() == DownloadRequest.Status.PENDING) {
            return ResponseEntity.badRequest().body("A pending request already exists");
        }
        DownloadRequest req = new DownloadRequest();
        req.setFile(file);
        req.setRequester(requester);
        req.setOwner(owner);
        req.setStatus(DownloadRequest.Status.PENDING);
        req.setRequestDate(new java.util.Date());
        downloadRequestRepository.save(req);
        return ResponseEntity.ok("Download request submitted to owner");
    }

    public ResponseEntity<?> respondDownloadRequest(Long requestId, boolean approve, int minutes, String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new UnauthorizedException("Missing or invalid Authorization header");
        }
        String token = authHeader.substring(7);
        String ownerUsername = jwtUtil.extractUsername(token);
        var reqOpt = downloadRequestRepository.findById(requestId);
        if (reqOpt.isEmpty()) {
            throw new ResourceNotFoundException("Request not found");
        }
        var req = reqOpt.get();
        if (!req.getOwner().getUsername().equals(ownerUsername)) {
            throw new UnauthorizedException("You are not the owner for this request");
        }
        if (req.getStatus() != DownloadRequest.Status.PENDING) {
            throw new UnauthorizedException("Request already processed");
        }
        req.setResponseDate(new java.util.Date());
        if (approve) {
            req.setStatus(DownloadRequest.Status.APPROVED);
            var shareToken = fileShareTokenService.createToken(req.getFile().getId(), req.getRequester().getId(), minutes);
            downloadRequestRepository.save(req);
            return ResponseEntity.ok(Map.of(
                "message", "Request approved",
                "token", shareToken.getToken(),
                "expiresAt", shareToken.getExpiryTime().toString()
            ));
        } else {
            req.setStatus(DownloadRequest.Status.REJECTED);
            downloadRequestRepository.save(req);
            return ResponseEntity.ok(Map.of(
                "message", "Request rejected"
            ));
        }
    }
}
