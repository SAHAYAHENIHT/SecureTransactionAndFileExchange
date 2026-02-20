package com.example.demo.service;

import com.example.demo.entity.FileTransfer;
import com.example.demo.entity.FileMetadata;
import com.example.demo.entity.User;
import com.example.demo.repository.FileTransferRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.FileMetadataRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.exception.UnauthorizedException;
import java.util.*;

@Service
public class FileShareService {
    @Autowired
    private FileTransferRepository fileTransferRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private FileMetadataRepository fileMetadataRepository;

    public ResponseEntity<?> getFilesSharedWithMe(String username) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            throw new ResourceNotFoundException("User not found");
        }
        List<FileTransfer> transfers = fileTransferRepository.findByRecipient(user);
        List<Map<String, Object>> result = new ArrayList<>();
        for (FileTransfer transfer : transfers) {
            FileMetadata file = fileMetadataRepository.findByFilename(transfer.getFilename());
            if (file != null) {
                Map<String, Object> map = new HashMap<>();
                map.put("filename", file.getFilename());
                map.put("originalFilename", file.getOriginalFilename());
                map.put("owner", file.getOwner());
                map.put("uploadDate", file.getUploadDate());
                map.put("size", file.getSize());
                map.put("sharedBy", transfer.getSender() != null ? transfer.getSender().getUsername() : null);
                map.put("sharedAt", transfer.getTransferDate());
                result.add(map);
            }
        }
        return ResponseEntity.ok(result);
    }

    public ResponseEntity<?> getFilesSharedByMe(String username) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            throw new ResourceNotFoundException("User not found");
        }
        List<FileTransfer> transfers = fileTransferRepository.findBySender(user);
        List<Map<String, Object>> result = new ArrayList<>();
        for (FileTransfer transfer : transfers) {
            FileMetadata file = fileMetadataRepository.findByFilename(transfer.getFilename());
            if (file != null) {
                Map<String, Object> map = new HashMap<>();
                map.put("filename", file.getFilename());
                map.put("originalFilename", file.getOriginalFilename());
                map.put("owner", file.getOwner());
                map.put("uploadDate", file.getUploadDate());
                map.put("size", file.getSize());
                map.put("sharedWith", transfer.getRecipient() != null ? transfer.getRecipient().getUsername() : null);
                map.put("sharedAt", transfer.getTransferDate());
                result.add(map);
            }
        }
        return ResponseEntity.ok(result);
    }
}
