package com.app.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Annotation to enforce role-based access control on endpoints
 * Usage: @RequiredRole("ADMIN") or @RequiredRole({"ADMIN", "MANAGER"})
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface RequiredRole {
    String[] value() default {"ADMIN", "MANAGER", "SIMPLE_USER"};
}

