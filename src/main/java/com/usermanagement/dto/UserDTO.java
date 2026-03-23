package com.usermanagement.dto;

import com.usermanagement.entity.User;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * DTO for sending user data to frontend
 * NOTE: No password field (security)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserDTO {
    private Long id;
    private String name;
    private String email;
    private User.UserRole role;

    // Student fields
    private String className;
    private String school;
    private String parentName;
    private String phoneNumber;
    private LocalDate dateOfBirth;
    private String address;
    private String bloodGroup;
    private String emergencyContact;

    // Other role fields
    private String license;      // Psychologist
    private String department;   // Content Admin

    // Metadata
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}