package com.example.demo.service;

import com.example.demo.entity.User;
import com.example.demo.entity.FileMetadata;
import com.example.demo.entity.Transaction;
import com.example.demo.entity.FileTransfer;
import com.example.demo.dto.UserDetailsDTO;
import com.example.demo.mapper.UserMapper;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.FileMetadataRepository;
import com.example.demo.repository.TransactionRepository;
import com.example.demo.repository.FileTransferRepository;
import org.springframework.beans.factory.annotation.Autowired;
import com.example.demo.entity.AuditLog;
import com.example.demo.repository.AuditLogRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.exception.UnauthorizedException;

import java.util.*;

@Service
public class AdminService {
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private FileMetadataRepository fileMetadataRepository;
    @Autowired
    private TransactionRepository transactionRepository;
    @Autowired
    private FileTransferRepository fileTransferRepository;

    @Autowired
    private AuditLogRepository auditLogRepository;

    public ResponseEntity<?> getAllUsersDetails() {
        List<User> users = userRepository.findAll();
        List<UserDetailsDTO> result = new ArrayList<>();
        for (User user : users) {
            if ("ADMIN".equalsIgnoreCase(user.getRole()) || "AUDITOR".equalsIgnoreCase(user.getRole())) continue;
            List<FileMetadata> files = fileMetadataRepository.findByOwner(user.getUsername());
            List<Transaction> transactions = transactionRepository.findByFromUserOrToUser(user, user);
            List<FileTransfer> transfers = fileTransferRepository.findBySenderOrRecipient(user, user);
            UserDetailsDTO dto = UserMapper.toUserDetailsDTO(user, files, transactions, transfers);
            result.add(dto);
        }
        return ResponseEntity.ok(result);
    }

    public ResponseEntity<?> approveUser(Long id) {
        Optional<User> userOpt = userRepository.findById(id);
        if (userOpt.isEmpty()) throw new ResourceNotFoundException("User not found");
        User user = userOpt.get();
        user.setStatus("ACTIVE");
        userRepository.save(user);
        // Log admin action
        AuditLog log = new AuditLog();
        log.setActionType("ADMIN_ACTION");
        log.setPerformedBy("ADMIN"); // Optionally, get actual admin username from context
        log.setDetails("Approved user: " + user.getUsername());
        log.setTimestamp(java.time.LocalDateTime.now());
        auditLogRepository.save(log);
        return ResponseEntity.ok("User approved.");
    }

    public ResponseEntity<?> deactivateUser(Long id) {
        Optional<User> userOpt = userRepository.findById(id);
        if (userOpt.isEmpty()) throw new ResourceNotFoundException("User not found");
        User user = userOpt.get();
        user.setStatus("INACTIVE");
        userRepository.save(user);
        // Log admin action
        AuditLog log = new AuditLog();
        log.setActionType("ADMIN_ACTION");
        log.setPerformedBy("ADMIN");
        log.setDetails("Deactivated user: " + user.getUsername());
        log.setTimestamp(java.time.LocalDateTime.now());
        auditLogRepository.save(log);
        return ResponseEntity.ok("User deactivated.");
    }

    public ResponseEntity<?> activateUser(Long id) {
        Optional<User> userOpt = userRepository.findById(id);
        if (userOpt.isEmpty()) throw new ResourceNotFoundException("User not found");
        User user = userOpt.get();
        user.setStatus("ACTIVE");
        userRepository.save(user);
        // Log admin action
        AuditLog log = new AuditLog();
        log.setActionType("ADMIN_ACTION");
        log.setPerformedBy("ADMIN");
        log.setDetails("Activated user: " + user.getUsername());
        log.setTimestamp(java.time.LocalDateTime.now());
        auditLogRepository.save(log);
        return ResponseEntity.ok("User activated.");
    }

    public ResponseEntity<?> deleteUser(Long id) {
        if (!userRepository.existsById(id)) throw new ResourceNotFoundException("User not found");
        // Optionally, get username before deleting
        User user = userRepository.findById(id).orElse(null);
        String username = user != null ? user.getUsername() : ("ID=" + id);
        userRepository.deleteById(id);
        // Log admin action
        AuditLog log = new AuditLog();
        log.setActionType("ADMIN_ACTION");
        log.setPerformedBy("ADMIN");
        log.setDetails("Deleted user: " + username);
        log.setTimestamp(java.time.LocalDateTime.now());
        auditLogRepository.save(log);
        return ResponseEntity.ok("User deleted.");
    }
}
