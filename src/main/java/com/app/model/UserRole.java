package com.app.model;

/**
 * User Role Enumeration
 * Defines all available roles in the system
 */
public enum UserRole {
    // ADMIN - Full access to all features
    ADMIN("ADMIN", "Full administrative access"),

    // MANAGER - Manage products, suppliers, and orders
    MANAGER("MANAGER", "Can manage products, suppliers, and purchase orders"),

    // SIMPLE_USER - View-only access
    SIMPLE_USER("SIMPLE_USER", "Limited access - can view but not edit");

    private final String name;
    private final String description;

    UserRole(String name, String description) {
        this.name = name;
        this.description = description;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    /**
     * Check if a given string is a valid role
     */
    public static boolean isValidRole(String role) {
        if (role == null || role.trim().isEmpty()) {
            return false;
        }
        String upperRole = role.toUpperCase();
        for (UserRole r : UserRole.values()) {
            if (r.name.equals(upperRole)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Get role from string
     */
    public static UserRole fromString(String role) {
        if (role == null || role.trim().isEmpty()) {
            return SIMPLE_USER;
        }
        String upperRole = role.toUpperCase();
        for (UserRole r : UserRole.values()) {
            if (r.name.equals(upperRole)) {
                return r;
            }
        }
        return SIMPLE_USER;
    }
}

