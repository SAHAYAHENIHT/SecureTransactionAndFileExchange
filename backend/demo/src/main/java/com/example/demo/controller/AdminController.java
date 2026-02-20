package com.example.demo.controller;

import com.example.demo.service.AdminService;
import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    @Autowired
    private AdminService adminService;

    @Autowired
    private UserRepository userRepository;
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/create-auditor")
    public ResponseEntity<?> createAuditor(@RequestBody User user) {
        if (userRepository.findByUsername(user.getUsername()) != null) {
            return ResponseEntity.badRequest().body("Username already exists");
        }
        user.setRole("AUDITOR");
        user.setStatus("ACTIVE");
        userRepository.save(user);
        return ResponseEntity.ok("Auditor user created successfully.");
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/users-details")
    public ResponseEntity<?> getAllUsersDetails() {
        return adminService.getAllUsersDetails();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/users/{id}/approve")
    public ResponseEntity<?> approveUser(@PathVariable Long id) {
        return adminService.approveUser(id);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/users/{id}/deactivate")
    public ResponseEntity<?> deactivateUser(@PathVariable Long id) {
        return adminService.deactivateUser(id);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/users/{id}/activate")
    public ResponseEntity<?> activateUser(@PathVariable Long id) {
        return adminService.activateUser(id);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/users/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable Long id) {
        return adminService.deleteUser(id);
    }
}
