package com.usermanagement.service;

import com.usermanagement.dto.*;
import com.usermanagement.entity.User;

import java.util.List;

/**
 * Service interface defining user operations
 * Interfaces allow multiple implementations and easier testing
 */
public interface UserService {

    // ═══════════════════════════════════════════════════════════════
    // EXISTING CRUD OPERATIONS
    // ═══════════════════════════════════════════════════════════════

    List<UserDTO> getAllUsers();

    UserDTO getUserById(Long id);

    UserDTO createUser(UserCreateDTO userCreateDTO);

    UserDTO updateUser(Long id, UserUpdateDTO userUpdateDTO);

    void deleteUser(Long id);

    List<UserDTO> getUsersByRole(User.UserRole role);

    List<UserDTO> getUsersByRoleAndSchool(User.UserRole role, String school);

    List<UserDTO> searchUsers(User.UserRole role, String search);

    List<String> getAllSchools();

    String resetPassword(Long id, PasswordResetDTO passwordResetDTO);

    // ═══════════════════════════════════════════════════════════════
    // ✅ NEW AUTHENTICATION METHODS
    // ═══════════════════════════════════════════════════════════════

    /**
     * Register a new user
     * @param request Registration details (email, password, role, etc.)
     * @return Created user entity
     * @throws BadRequestException if email already exists
     */
    User registerUser(RegisterRequest request);

    /**
     * Find user by email (for authentication)
     * @param email User's email
     * @return User entity
     * @throws ResourceNotFoundException if user not found
     */
    User findByEmail(String email);
}