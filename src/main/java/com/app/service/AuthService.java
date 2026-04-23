package com.app.service;

import com.app.model.User;
import com.app.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    // Inject BCryptPasswordEncoder (created in SecurityConfig)
    @Autowired
    private PasswordEncoder passwordEncoder;

    // In-memory session storage (in production, use Redis or JWT)
    private Map<String, User> activeSessions = new HashMap<>();

    /**
     * Registration method - Creates a new user account with role
     *
     * @param username - User's desired username
     * @param password - User's password (will be hashed)
     * @param email - User's email address
     * @param fullName - User's full name
     * @param role - User's role (ADMIN, MANAGER, SIMPLE_USER)
     * @return Map with user data
     */
    public Map<String, Object> register(String username, String password, String email, String fullName, String role) {
        System.out.println("=== REGISTRATION ATTEMPT ===");
        System.out.println("Username: " + username + ", Email: " + email + ", Role: " + role);

        // Check if username already exists
        if (userRepository.existsByUsername(username)) {
            System.out.println("✗ Username already exists: " + username);
            throw new RuntimeException("Username already exists");
        }

        // Check if email already exists
        if (userRepository.existsByEmail(email)) {
            System.out.println("✗ Email already exists: " + email);
            throw new RuntimeException("Email already registered");
        }

        // Validate password length (minimum 6 characters)
        if (password.length() < 6) {
            System.out.println("✗ Password too short");
            throw new RuntimeException("Password must be at least 6 characters long");
        }

        // Validate role
        String assignedRole = validateAndAssignRole(role);

        try {
            // Create new user with hashed password and assigned role
            User newUser = new User(
                username,
                passwordEncoder.encode(password),
                email,
                fullName,
                assignedRole
            );

            User savedUser = userRepository.save(newUser);
            System.out.println("✓ User registered successfully: " + username + " with role: " + assignedRole);

            // Return user data (without password)
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Registration successful");
            response.put("user", Map.of(
                "id", savedUser.getId(),
                "username", savedUser.getUsername(),
                "email", savedUser.getEmail(),
                "fullName", savedUser.getFullName(),
                "role", savedUser.getRole()
            ));

            return response;
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            System.out.println("ERROR: Failed to register user: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Failed to register user. Please try again.");
        }
    }

    /**
     * Validate and assign role to user
     * Valid roles: ADMIN, MANAGER, SIMPLE_USER
     */
    private String validateAndAssignRole(String role) {
        if (role == null || role.trim().isEmpty()) {
            System.out.println("No role specified, assigning default SIMPLE_USER");
            return "SIMPLE_USER";
        }

        String upperRole = role.trim().toUpperCase();

        if (upperRole.equals("ADMIN") || upperRole.equals("MANAGER") || upperRole.equals("SIMPLE_USER")) {
            System.out.println("Valid role assigned: " + upperRole);
            return upperRole;
        } else {
            System.out.println("Invalid role: " + upperRole + ", assigning default SIMPLE_USER");
            return "SIMPLE_USER";
        }
    }

    /**
     * Login method with BCrypt password verification
     * 
     * How it works:
     * 1. Find user by username
     * 2. Use passwordEncoder.matches() to compare plain password with stored hash
     * 3. BCrypt automatically extracts salt from stored hash and compares
     * 
     * @param username - User's username
     * @param password - Plain text password from login form
     * @return Map with token and user data
     */
    public Map<String, Object> login(String username, String password) {
        System.out.println("=== LOGIN ATTEMPT ===");
        System.out.println("Username: " + username);
        System.out.println("Password length: " + (password != null ? password.length() : 0));
        
        Optional<User> userOpt;
        try {
            userOpt = userRepository.findByUsername(username);
            System.out.println("Database lookup result: " + (userOpt.isPresent() ? "Found user" : "User not found"));
        } catch (Exception e) {
            System.out.println("ERROR: Database lookup failed: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Invalid username or password");
        }

        if (!userOpt.isPresent()) {
            System.out.println("✗ User not found in database");
            throw new RuntimeException("Invalid username or password");
        }

        User user = userOpt.get();
        System.out.println("User found in database: " + user.getUsername());

        // Verify password using BCrypt
        boolean passwordMatches = false;
        try {
            passwordMatches = passwordEncoder.matches(password, user.getPassword());
        } catch (Exception e) {
            System.out.println("BCrypt verification failed, trying plain text comparison");
            // If BCrypt fails, check plain text as last resort (for backward compatibility)
            passwordMatches = password.equals(user.getPassword());
        }

        if (!passwordMatches) {
            System.out.println("✗ Password mismatch");
            throw new RuntimeException("Invalid username or password");
        }
        System.out.println("✓ Password verified");

        System.out.println("=== LOGIN SUCCESS ===");

        // Generate session token
        String sessionToken = UUID.randomUUID().toString();
        activeSessions.put(sessionToken, user);

        Map<String, Object> response = new HashMap<>();
        response.put("token", sessionToken);
        response.put("user", Map.of(
            "id", user.getId(),
            "username", user.getUsername(),
            "email", user.getEmail(),
            "fullName", user.getFullName(),
            "role", user.getRole()
        ));

        return response;
    }


    public void logout(String token) {
        activeSessions.remove(token);
    }

    public User validateToken(String token) {
        return activeSessions.get(token);
    }

    public boolean isTokenValid(String token) {
        return token != null && activeSessions.containsKey(token);
    }
}
