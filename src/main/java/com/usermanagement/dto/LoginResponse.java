package com.usermanagement.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Login Response DTO
 * Returned after successful login or registration
 *
 * Example Response:
 * {
 *   "token": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJqb2huQGV4YW1wbGUuY29tIi...",
 *   "email": "john@example.com",
 *   "name": "John Doe",
 *   "role": "STUDENT",
 *   "message": "Login successful"
 * }
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponse {

    /**
     * JWT token for authentication
     * Client must include this in Authorization header for protected endpoints
     * Header format: "Authorization: Bearer <token>"
     */
    private String token;

    /**
     * User's email address
     */
    private String email;

    /**
     * User's full name
     */
    private String name;

    /**
     * User's role (STUDENT, SCHOOL_ADMIN, PSYCHOLOGIST, CONTENT_ADMIN)
     */
    private String role;

    /**
     * Success message
     */
    private String message;
}