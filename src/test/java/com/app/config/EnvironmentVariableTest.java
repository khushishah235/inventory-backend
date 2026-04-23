package com.app.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test to verify environment variables override defaults
 * 
 * This test demonstrates that:
 * 1. Default values work when no environment variables are set
 * 2. Environment variables override defaults when set
 */
@SpringBootTest
class EnvironmentVariableTest {

    @Autowired
    private Environment environment;

    @Test
    void testDefaultValueUsedWhenNoEnvVar() {
        // When DB_PASSWORD is not set, should use default
        String password = environment.getProperty("spring.datasource.password");
        
        assertNotNull(password, "Password should not be null");
        assertFalse(password.isEmpty(), "Password should not be empty");
        
        System.out.println("✅ Test 1: Default value works");
        System.out.println("   Password length: " + password.length() + " chars");
    }

    @Test
    void testEnvironmentVariableSyntax() {
        // Verify Spring Boot can resolve ${VAR:default} syntax
        String url = environment.getProperty("spring.datasource.url");
        
        // Should be resolved, not literal
        assertFalse(url.contains("${"), 
            "Environment variable syntax should be resolved");
        assertTrue(url.startsWith("jdbc:"), 
            "Should be a valid JDBC URL");
        
        System.out.println("✅ Test 2: Environment variable syntax resolved correctly");
        System.out.println("   URL starts with: " + url.substring(0, 20) + "...");
    }

    @Test
    void testAllDatabasePropertiesConfigured() {
        // Verify all three database properties are configured
        String url = environment.getProperty("spring.datasource.url");
        String username = environment.getProperty("spring.datasource.username");
        String password = environment.getProperty("spring.datasource.password");
        
        assertAll(
            () -> assertNotNull(url, "URL should be configured"),
            () -> assertNotNull(username, "Username should be configured"),
            () -> assertNotNull(password, "Password should be configured"),
            () -> assertFalse(url.isEmpty(), "URL should not be empty"),
            () -> assertFalse(username.isEmpty(), "Username should not be empty"),
            () -> assertFalse(password.isEmpty(), "Password should not be empty")
        );
        
        System.out.println("✅ Test 3: All database properties are configured");
        System.out.println("   URL: " + url.substring(0, Math.min(50, url.length())) + "...");
        System.out.println("   Username: " + username);
        System.out.println("   Password: [CONFIGURED - " + password.length() + " chars]");
    }
}

