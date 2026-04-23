package com.app.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Security Configuration
 * 
 * This class provides a BCryptPasswordEncoder bean that we'll use to hash passwords.
 * BCrypt automatically handles salting - each password gets a unique salt.
 * 
 * Why BCrypt?
 * - It's slow by design (makes brute force attacks harder)
 * - Automatically generates and stores salt with each hash
 * - Industry standard for password hashing
 */
@Configuration
public class SecurityConfig {

    /**
     * Creates a BCryptPasswordEncoder bean.
     * 
     * BCrypt strength (10) means 2^10 = 1024 rounds of hashing.
     * Higher = more secure but slower. 10 is a good balance.
     * 
     * @return BCryptPasswordEncoder instance
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(10); // Strength factor of 10
    }
}

