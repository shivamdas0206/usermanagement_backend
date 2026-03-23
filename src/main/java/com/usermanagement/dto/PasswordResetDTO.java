package com.usermanagement.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for password reset
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PasswordResetDTO {
    private String newPassword;
}