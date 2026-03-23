package com.usermanagement.dto;

import com.usermanagement.entity.User;
import jakarta.validation.constraints.Email;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * DTO for updating existing users
 * All fields optional (only update what's provided)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserUpdateDTO {
    private String name;

    @Email(message = "Email should be valid")
    private String email;

    private String password;  // Optional - only if changing password
    private User.UserRole role;

    // All other fields optional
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