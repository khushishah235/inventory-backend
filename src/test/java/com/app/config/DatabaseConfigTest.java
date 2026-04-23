package com.app.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;
import org.springframework.test.context.TestPropertySource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test class to verify database configuration uses environment variables correctly
 */
@SpringBootTest
class DatabaseConfigTest {

    @Autowired
    private Environment environment;

    @Test
    void testDatabaseUrlConfiguration() {
        // Test that DB_URL can be read (will use default if not set)
        String dbUrl = environment.getProperty("spring.datasource.url");
        assertNotNull(dbUrl, "Database URL should not be null");
        assertTrue(dbUrl.contains("mysql"), "Database URL should contain mysql");
        System.out.println("✅ Database URL: " + dbUrl);
    }

    @Test
    void testDatabaseUsernameConfiguration() {
        // Test that DB_USERNAME can be read (will use default if not set)
        String dbUsername = environment.getProperty("spring.datasource.username");
        assertNotNull(dbUsername, "Database username should not be null");
        System.out.println("✅ Database Username: " + dbUsername);
    }

    @Test
    void testDatabasePasswordConfiguration() {
        // Test that DB_PASSWORD can be read (will use default if not set)
        String dbPassword = environment.getProperty("spring.datasource.password");
        assertNotNull(dbPassword, "Database password should not be null");
        // Don't print actual password for security, just verify it exists
        assertFalse(dbPassword.isEmpty(), "Database password should not be empty");
        System.out.println("✅ Database Password: [CONFIGURED] (length: " + dbPassword.length() + " chars)");
    }

    @Test
    void testEnvironmentVariableResolution() {
        // Test that Spring Boot can resolve ${VARIABLE:default} syntax
        String resolvedUrl = environment.getProperty("spring.datasource.url");
        assertNotNull(resolvedUrl, "Spring should resolve environment variable syntax");
        
        // Verify it's not the literal string "${DB_URL:...}"
        assertFalse(resolvedUrl.startsWith("${"), 
            "Environment variable should be resolved, not literal");
        
        System.out.println("✅ Environment variable resolution: WORKING");
    }
}

