package com.usermanagement.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Login Request DTO
 * Contains credentials for user authentication
 *
 * Example Request:
 * {
 *   "email": "john@example.com",
 *   "password": "Pass@123"
 * }
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginRequest {

    /**
     * User's email address (used as username)
     */
    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    /**
     * User's password (plain text - will be compared with BCrypt hash)
     */
    @NotBlank(message = "Password is required")
    private String password;
}