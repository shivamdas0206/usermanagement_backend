package com.usermanagement.controller;

import com.usermanagement.dto.PasswordResetDTO;
import com.usermanagement.dto.UserCreateDTO;
import com.usermanagement.dto.UserDTO;
import com.usermanagement.dto.UserUpdateDTO;
import com.usermanagement.entity.User;
import com.usermanagement.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:3000")
public class UserController {

    private final UserService userService;

    // ✅ GET CURRENT USER
    @GetMapping("/me")
    public ResponseEntity<Map<String, Object>> getCurrentUser(@AuthenticationPrincipal User user) {

        Map<String, Object> response = new HashMap<>();
        response.put("id", user.getId());
        response.put("name", user.getName());
        response.put("email", user.getEmail());

        // Mask SUPER_ADMIN
        if (user.getRole() == User.UserRole.SUPER_ADMIN) {
            response.put("role", "ADMIN");
        } else {
            response.put("role", user.getRole());
        }

        response.put("enabled", user.isEnabled());

        return ResponseEntity.ok(response);
    }

    // ✅ GET USERS (SUPER_ADMIN ADDED HERE)
    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','PSYCHOLOGIST','CONTENT_ADMIN')")
    public ResponseEntity<List<UserDTO>> getUsers(
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String school,
            @RequestParam(required = false) String search) {

        List<UserDTO> users;

        if (role != null) {
            User.UserRole userRole = User.UserRole.valueOf(role.toUpperCase());

            if (search != null && !search.isEmpty()) {
                users = userService.searchUsers(userRole, search);
            } else if (school != null && !school.isEmpty()) {
                users = userService.getUsersByRoleAndSchool(userRole, school);
            } else {
                users = userService.getUsersByRole(userRole);
            }
        } else {
            users = userService.getAllUsers();
        }

        return ResponseEntity.ok(users);
    }

    // ✅ GET USER BY ID
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','PSYCHOLOGIST','CONTENT_ADMIN')")
    public ResponseEntity<UserDTO> getUserById(@PathVariable Long id) {
        UserDTO user = userService.getUserById(id);

        if ("SUPER_ADMIN".equalsIgnoreCase(user.getRole().toString())) {
            throw new RuntimeException("Access denied");
        }

        return ResponseEntity.ok(user);
    }

    // ✅ GET SCHOOLS
    @GetMapping("/schools")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','CONTENT_ADMIN')")
    public ResponseEntity<List<String>> getAllSchools() {
        return ResponseEntity.ok(userService.getAllSchools());
    }

    // ✅ CREATE USER
    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','CONTENT_ADMIN')")
    public ResponseEntity<UserDTO> createUser(@Valid @RequestBody UserCreateDTO userCreateDTO) {

        if (userCreateDTO.getRole() == User.UserRole.SUPER_ADMIN) {
            throw new RuntimeException("Cannot create SUPER_ADMIN");
        }

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(userService.createUser(userCreateDTO));
    }

    // ✅ UPDATE USER
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','CONTENT_ADMIN')")
    public ResponseEntity<UserDTO> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UserUpdateDTO userUpdateDTO) {

        UserDTO existing = userService.getUserById(id);

        if ("SUPER_ADMIN".equalsIgnoreCase(existing.getRole().toString())) {
            throw new RuntimeException("Cannot modify SUPER_ADMIN");
        }

        if (userUpdateDTO.getRole() == User.UserRole.SUPER_ADMIN) {
            throw new RuntimeException("Cannot assign SUPER_ADMIN role");
        }

        return ResponseEntity.ok(userService.updateUser(id, userUpdateDTO));
    }

    // ✅ DELETE USER
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','CONTENT_ADMIN')")
    public ResponseEntity<Map<String, String>> deleteUser(@PathVariable Long id) {

        UserDTO existing = userService.getUserById(id);

        if ("SUPER_ADMIN".equalsIgnoreCase(existing.getRole().toString())) {
            throw new RuntimeException("Cannot delete SUPER_ADMIN");
        }

        userService.deleteUser(id);

        Map<String, String> response = new HashMap<>();
        response.put("message", "User deleted successfully");

        return ResponseEntity.ok(response);
    }

    // ✅ RESET PASSWORD
    @PostMapping("/{id}/reset-password")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SCHOOL_ADMIN','CONTENT_ADMIN')")
    public ResponseEntity<Map<String, String>> resetPassword(
            @PathVariable Long id,
            @Valid @RequestBody PasswordResetDTO passwordResetDTO) {

        UserDTO existing = userService.getUserById(id);

        if ("SUPER_ADMIN".equalsIgnoreCase(existing.getRole().toString())) {
            throw new RuntimeException("Cannot reset SUPER_ADMIN password");
        }

        String newPassword = userService.resetPassword(id, passwordResetDTO);

        Map<String, String> response = new HashMap<>();
        response.put("message", "Password reset successfully");
        response.put("newPassword", newPassword);

        return ResponseEntity.ok(response);
    }
}