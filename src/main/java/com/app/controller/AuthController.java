package com.app.controller;

import com.app.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:5173")
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String, String> registrationData) {
        System.out.println("=== AUTH CONTROLLER: Registration Request ===");
        try {
            String username = registrationData.get("username");
            String password = registrationData.get("password");
            String email = registrationData.get("email");
            String fullName = registrationData.get("fullName");
            String role = registrationData.get("role"); // Get role from request
            
            System.out.println("Received registration data - Username: " + username + ", Email: " + email + ", Role: " + role);

            if (username == null || password == null || email == null || fullName == null || 
                username.trim().isEmpty() || password.trim().isEmpty() || email.trim().isEmpty() || fullName.trim().isEmpty()) {
                System.out.println("✗ Missing registration fields");
                Map<String, String> error = new HashMap<>();
                error.put("error", "Username, password, email, and full name are required");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }

            Map<String, Object> response = authService.register(
                username.trim(), 
                password.trim(), 
                email.trim(), 
                fullName.trim(),
                role
            );
            System.out.println("✓ Registration successful");
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (RuntimeException e) {
            System.out.println("✗ RuntimeException: " + e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        } catch (Exception e) {
            System.out.println("✗ Exception: " + e.getMessage());
            e.printStackTrace();
            Map<String, String> error = new HashMap<>();
            error.put("error", "An error occurred during registration");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> credentials) {
        System.out.println("=== AUTH CONTROLLER: Login Request ===");
        try {
            String username = credentials.get("username");
            String password = credentials.get("password");
            
            System.out.println("Received credentials - Username: " + username + ", Password present: " + (password != null));

            if (username == null || password == null || username.trim().isEmpty() || password.trim().isEmpty()) {
                System.out.println("✗ Missing credentials");
                Map<String, String> error = new HashMap<>();
                error.put("error", "Username and password are required");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }

            Map<String, Object> response = authService.login(username.trim(), password);
            System.out.println("✓ Login successful, returning response");
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            System.out.println("✗ RuntimeException: " + e.getMessage());
            e.printStackTrace();
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
        } catch (Exception e) {
            System.out.println("✗ Exception: " + e.getMessage());
            e.printStackTrace();
            Map<String, String> error = new HashMap<>();
            error.put("error", "An error occurred during login: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @GetMapping("/validate")
    public ResponseEntity<?> validateToken(@RequestHeader(value = "Authorization", required = false) String token) {
        try {
            if (token == null || !token.startsWith("Bearer ")) {
                Map<String, Boolean> response = new HashMap<>();
                response.put("valid", false);
                return ResponseEntity.ok(response);
            }

            String sessionToken = token.substring(7);
            boolean isValid = authService.isTokenValid(sessionToken);
            
            Map<String, Boolean> response = new HashMap<>();
            response.put("valid", isValid);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Boolean> response = new HashMap<>();
            response.put("valid", false);
            return ResponseEntity.ok(response);
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(@RequestHeader(value = "Authorization", required = false) String token) {
        try {
            if (token != null && token.startsWith("Bearer ")) {
                String sessionToken = token.substring(7);
                authService.logout(sessionToken);
            }
            Map<String, String> response = new HashMap<>();
            response.put("message", "Logged out successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "An error occurred during logout");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }
}

