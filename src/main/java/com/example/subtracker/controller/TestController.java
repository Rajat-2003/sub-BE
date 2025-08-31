package com.example.subtracker.controller;

import com.example.subtracker.model.User;
import com.example.subtracker.repository.UserRepository;
import com.example.subtracker.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/test")
public class TestController {

    @Autowired
    private EmailService emailService;

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/send-test-email")
    public ResponseEntity<String> sendTestEmail() {
        try {
            // Get first user for testing
            User user = userRepository.findAll().stream().findFirst().orElse(null);
            if (user != null) {
                emailService.sendWelcomeEmail(user);
                return ResponseEntity.ok("Test email sent to: " + user.getEmail());
            }
            return ResponseEntity.badRequest().body("No users found");
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error: " + e.getMessage());
        }
    }
}