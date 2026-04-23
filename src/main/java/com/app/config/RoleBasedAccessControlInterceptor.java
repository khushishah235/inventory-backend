package com.app.config;

import com.app.annotation.RequiredRole;
import com.app.model.User;
import com.app.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Arrays;

/**
 * Interceptor to check user roles before executing endpoint methods
 */
@Component
public class RoleBasedAccessControlInterceptor implements HandlerInterceptor {

    @Autowired
    private AuthService authService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // Check if handler has @RequiredRole annotation
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }

        HandlerMethod handlerMethod = (HandlerMethod) handler;
        RequiredRole requiredRole = handlerMethod.getMethodAnnotation(RequiredRole.class);

        // If no @RequiredRole annotation, allow access
        if (requiredRole == null) {
            return true;
        }

        // Get token from Authorization header
        String token = getTokenFromRequest(request);
        if (token == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("{\"error\": \"No authentication token provided\"}");
            return false;
        }

        // Validate token and get user
        User user = authService.validateToken(token);
        if (user == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("{\"error\": \"Invalid or expired token\"}");
            return false;
        }

        // Check if user's role is allowed
        String[] allowedRoles = requiredRole.value();
        String userRole = user.getRole();

        if (!Arrays.asList(allowedRoles).contains(userRole)) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.getWriter().write("{\"error\": \"Access denied. Required roles: " + Arrays.toString(allowedRoles) + "\"}");
            return false;
        }

        // Allow access
        return true;
    }

    /**
     * Extract Bearer token from Authorization header
     */
    private String getTokenFromRequest(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            return header.substring(7);
        }
        return null;
    }
}

