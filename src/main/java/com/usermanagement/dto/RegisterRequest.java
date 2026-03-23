package com.usermanagement.dto;

import com.usermanagement.entity.User.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * Register Request DTO
 * Contains all fields needed to create a new user account
 *
 * Example Request (Student):
 * {
 *   "name": "John Doe",
 *   "email": "john@example.com",
 *   "password": "Pass@123",
 *   "role": "STUDENT",
 *   "className": "4th Standard",
 *   "school": "TIGPS",
 *   "parentName": "Jane Doe",
 *   "phoneNumber": "9876543210"
 * }
 *
 * Example Request (School Admin):
 * {
 *   "name": "Admin User",
 *   "email": "admin@school.com",
 *   "password": "Admin@123",
 *   "role": "SCHOOL_ADMIN",
 *   "school": "TIGPS"
 * }
 *
 * Example Request (Psychologist):
 * {
 *   "name": "Dr. Smith",
 *   "email": "dr.smith@example.com",
 *   "password": "Doc@123",
 *   "role": "PSYCHOLOGIST",
 *   "license": "PSY-12345"
 * }
 *
 * Example Request (Content Admin):
 * {
 *   "name": "Content Manager",
 *   "email": "content@example.com",
 *   "password": "Content@123",
 *   "role": "CONTENT_ADMIN",
 *   "department": "Curriculum"
 * }
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegisterRequest {

    // ═══════════════════════════════════════════════════════════════
    // REQUIRED FIELDS (All Users)
    // ═══════════════════════════════════════════════════════════════

    @NotBlank(message = "Name is required")
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 6, message = "Password must be at least 6 characters")
    private String password;

    @NotNull(message = "Role is required")
    private UserRole role;

    // ═══════════════════════════════════════════════════════════════
    // STUDENT-SPECIFIC FIELDS
    // ═══════════════════════════════════════════════════════════════

    private String className;       // e.g., "4th Standard"
    private String school;          // e.g., "TIGPS"
    private String parentName;      // e.g., "Jane Doe"
    private String phoneNumber;     // e.g., "9876543210"
    private LocalDate dateOfBirth;  // e.g., "2010-05-15"
    private String address;         // e.g., "123 Main St, City"
    private String bloodGroup;      // e.g., "O+"
    private String emergencyContact; // e.g., "9876543211"

    // ═══════════════════════════════════════════════════════════════
    // PSYCHOLOGIST-SPECIFIC FIELDS
    // ═══════════════════════════════════════════════════════════════

    private String license;  // e.g., "PSY-12345"

    // ═══════════════════════════════════════════════════════════════
    // CONTENT_ADMIN-SPECIFIC FIELDS
    // ═══════════════════════════════════════════════════════════════

    private String department;  // e.g., "Curriculum"
}