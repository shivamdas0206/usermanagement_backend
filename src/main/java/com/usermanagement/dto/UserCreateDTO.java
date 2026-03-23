package com.usermanagement.dto;

import com.usermanagement.entity.User;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * DTO for creating new users
 * Includes validation rules
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserCreateDTO {

    @NotBlank(message = "Name is required")  // Cannot be null or empty
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Email should be valid")  // Must be valid email format
    private String email;

    @NotBlank(message = "Password is required")
    private String password;

    @NotNull(message = "Role is required")
    private User.UserRole role;

    // Optional fields (required based on role, validated in service)
    private String className;
    private String school;
    private String parentName;
    private String phoneNumber;
    private LocalDate dateOfBirth;
    private String address;
    private String bloodGroup;
    private String emergencyContact;
    private String license;
    private String department;
}