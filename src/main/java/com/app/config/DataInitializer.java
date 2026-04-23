package com.app.config;

import com.app.model.User;
import com.app.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * DataInitializer - Initialization on application startup
 * 
 * NOTE: User initialization has been moved to registration endpoint.
 * Users should be created through the /api/auth/register endpoint.
 * This class can be used for other data initialization in the future.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    // Inject PasswordEncoder to hash passwords
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // No hardcoded user initialization
        // Users should be created through registration endpoint
        System.out.println("Application started. Please use /api/auth/register to create users.");
    }
}

