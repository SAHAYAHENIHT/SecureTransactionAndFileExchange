    package com.example.demo.service;

    import org.springframework.beans.factory.annotation.Autowired;
    import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
    import org.springframework.stereotype.Service;
    import java.util.HashMap;
    import java.util.Map;
    import com.example.demo.entity.User;
    import com.example.demo.repository.UserRepository;
    import com.example.demo.security.JwtUtil;
    import com.example.demo.entity.AuditLog;
    import com.example.demo.repository.AuditLogRepository;

    @Service
    public class AuthService {
        @Autowired
        private UserRepository userRepository;
        @Autowired
        private JwtUtil jwtUtil;
        private BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

        @Autowired
        private AuditLogRepository auditLogRepository;

        public String register(User user) {
            if (userRepository.findByUsername(user.getUsername()) != null) {
                return "Username already exists";
            }
            user.setPassword(passwordEncoder.encode(user.getPassword()));
            user.setStatus("PENDING"); // New users must be approved by admin
            userRepository.save(user);
            return "User registered successfully. Awaiting admin approval.";
        }

        public Map<String, Object> login(User user) {
            User existingUser = userRepository.findByEmail(user.getEmail());
            Map<String, Object> response = new HashMap<>();
            boolean success = false;
            String details;
            if (existingUser == null || !passwordEncoder.matches(user.getPassword(), existingUser.getPassword())) {
                response.put("error", "Invalid credentials");
                details = "Failed login attempt for email: " + user.getEmail();
            } else if (!"ACTIVE".equalsIgnoreCase(existingUser.getStatus())) {
                response.put("error", "Account not active. Please contact admin.");
                details = "Inactive account login attempt for: " + existingUser.getUsername();
            } else {
                String token = jwtUtil.generateTokenWithRole(existingUser.getUsername(), existingUser.getRole());
                response.put("token", token);
                response.put("username", existingUser.getUsername());
                response.put("role", existingUser.getRole());
                details = "Successful login for: " + existingUser.getUsername();
                success = true;
            }
            // Log the login attempt
            AuditLog log = new AuditLog();
            log.setActionType("LOGIN");
            log.setPerformedBy(existingUser != null ? existingUser.getUsername() : user.getEmail());
            log.setDetails(details);
            log.setTimestamp(java.time.LocalDateTime.now());
            auditLogRepository.save(log);
            return response;
        }

        public String getUsernameFromToken(String token) {
            return jwtUtil.extractUsername(token);
        }

        public User getUserByUsername(String username) {
            return userRepository.findByUsername(username);
        }

        public String updateUsername(String token, String newUsername) {
            String currentUsername = jwtUtil.extractUsername(token);
            if (userRepository.findByUsername(newUsername) != null) {
                return "Username already exists";
            }
            User user = userRepository.findByUsername(currentUsername);
            if (user == null) {
                throw new RuntimeException("User not found");
            }
            user.setUsername(newUsername);
            userRepository.save(user);
            return "Username updated successfully";
        }

        public String updatePassword(String token, String oldPassword, String newPassword) {
            String username = jwtUtil.extractUsername(token);
            User user = userRepository.findByUsername(username);
            if (user == null) {
                throw new RuntimeException("User not found");
            }
            if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
                return "Incorrect old password";
            }
            user.setPassword(passwordEncoder.encode(newPassword));
            userRepository.save(user);
            return "Password updated successfully";
        }
    }
