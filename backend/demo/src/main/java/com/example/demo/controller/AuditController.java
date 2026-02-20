package com.example.demo.controller;

import com.example.demo.entity.AuditLog;
import com.example.demo.repository.AuditLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequestMapping("/api/audit")
public class AuditController {
    @Autowired
    private AuditLogRepository auditLogRepository;

    @PreAuthorize("hasRole('AUDITOR')")
    @GetMapping("/logins")
    public ResponseEntity<List<AuditLog>> getLoginLogs() {
        List<AuditLog> logs = auditLogRepository.findByActionType("LOGIN");
        return ResponseEntity.ok(logs);
    }

    @PreAuthorize("hasRole('AUDITOR')")
    @GetMapping("/admin-actions")
    public ResponseEntity<List<AuditLog>> getAdminActionLogs() {
        List<AuditLog> logs = auditLogRepository.findByActionType("ADMIN_ACTION");
        return ResponseEntity.ok(logs);
    }
}
