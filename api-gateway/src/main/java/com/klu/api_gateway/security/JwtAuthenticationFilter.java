package com.klu.api_gateway.security;

import java.io.IOException;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthenticationFilter implements HandlerInterceptor {

    private final JwtUtil jwtUtil;

    public JwtAuthenticationFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    public boolean preHandle(
            HttpServletRequest request,
            HttpServletResponse response,
            Object handler) throws IOException {

        String path = request.getRequestURI();

        // Public authentication APIs
        if (path.startsWith("/auth")) {
            return true;
        }

        // Only protect our API routes
        if (!path.startsWith("/api/")) {
            return true;
        }

        String authorization =
                request.getHeader("Authorization");

        if (authorization == null ||
            !authorization.startsWith("Bearer ")) {

            response.setStatus(HttpStatus.UNAUTHORIZED.value());
            response.setContentType("application/json");

            response.getWriter().write(
                "{\"error\":\"JWT token is required\"}"
            );

            return false;
        }

        String token =
                authorization.substring(7);

        if (!jwtUtil.isValidToken(token)) {

            response.setStatus(HttpStatus.UNAUTHORIZED.value());
            response.setContentType("application/json");

            response.getWriter().write(
                "{\"error\":\"Invalid or expired JWT token\"}"
            );

            return false;
        }

        return true;
    }
}