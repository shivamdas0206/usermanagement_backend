package com.usermanagement.service;

import com.usermanagement.dto.*;
import com.usermanagement.entity.User;
import com.usermanagement.exception.BadRequestException;
import com.usermanagement.exception.ResourceNotFoundException;
import com.usermanagement.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final ModelMapper modelMapper;
    private final PasswordEncoder passwordEncoder;

    // ================= CURRENT USER =================

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Current user not found"));
    }

    private String getCurrentUsername() {
        return getCurrentUser().getEmail();
    }

    // ================= RBAC CHECK =================

    // ✅ FIXED: Was checking for ADMIN only — now checks SUPER_ADMIN and ADMIN
    private void checkAdminAccess() {
        User.UserRole role = getCurrentUser().getRole();
        if (role != User.UserRole.SUPER_ADMIN && role != User.UserRole.ADMIN) {
            throw new AccessDeniedException("Only ADMIN can perform this action");
        }
    }

    private void checkSchoolAccess(User targetUser) {
        User currentUser = getCurrentUser();

        if (currentUser.getRole() == User.UserRole.SCHOOL_ADMIN) {
            if (!currentUser.getSchool().equals(targetUser.getSchool())) {
                throw new AccessDeniedException("Cannot access users from another school");
            }
        }
    }

    // ================= GET ALL USERS =================

    @Override
    public List<UserDTO> getAllUsers() {
        User currentUser = getCurrentUser();

        if (currentUser.getRole() == User.UserRole.SCHOOL_ADMIN) {
            return userRepository.findBySchool(currentUser.getSchool()).stream()
                    .map(user -> modelMapper.map(user, UserDTO.class))
                    .collect(Collectors.toList());
        }

        return userRepository.findAll().stream()
                .map(user -> modelMapper.map(user, UserDTO.class))
                .collect(Collectors.toList());
    }

    // ================= GET USER =================

    @Override
    public UserDTO getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        checkSchoolAccess(user);

        return modelMapper.map(user, UserDTO.class);
    }

    // ================= CREATE =================

    @Override
    @Transactional
    public UserDTO createUser(UserCreateDTO dto) {

        User currentUser = getCurrentUser();

        if (currentUser.getRole() == User.UserRole.PSYCHOLOGIST ||
                currentUser.getRole() == User.UserRole.CONTENT_ADMIN) {
            throw new AccessDeniedException("Not allowed to create users");
        }

        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new BadRequestException("Email already exists");
        }

        validateRoleSpecificFields(dto);

        User user = modelMapper.map(dto, User.class);
        user.setPassword(passwordEncoder.encode(dto.getPassword()));

        // SCHOOL_ADMIN can only create users in their school
        if (currentUser.getRole() == User.UserRole.SCHOOL_ADMIN) {
            user.setSchool(currentUser.getSchool());
        }

        user.setCreatedBy(getCurrentUsername());
        user.setUpdatedBy(getCurrentUsername());

        return modelMapper.map(userRepository.save(user), UserDTO.class);
    }

    // ================= UPDATE =================

    @Override
    @Transactional
    public UserDTO updateUser(Long id, UserUpdateDTO dto) {

        User existingUser = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        checkSchoolAccess(existingUser);

        User currentUser = getCurrentUser();

        if (currentUser.getRole() == User.UserRole.PSYCHOLOGIST ||
                currentUser.getRole() == User.UserRole.CONTENT_ADMIN) {
            throw new AccessDeniedException("Not allowed to update users");
        }

        if (dto.getEmail() != null &&
                !dto.getEmail().equals(existingUser.getEmail()) &&
                userRepository.existsByEmail(dto.getEmail())) {
            throw new BadRequestException("Email already exists");
        }

        if (dto.getName() != null) existingUser.setName(dto.getName());
        if (dto.getEmail() != null) existingUser.setEmail(dto.getEmail());

        if (dto.getPassword() != null && !dto.getPassword().isEmpty()) {
            existingUser.setPassword(passwordEncoder.encode(dto.getPassword()));
        }

        if (dto.getRole() != null) {
            existingUser.setRole(dto.getRole());
        }

        updateRoleSpecificFields(existingUser, dto);

        existingUser.setUpdatedBy(getCurrentUsername());

        return modelMapper.map(userRepository.save(existingUser), UserDTO.class);
    }

    // ================= DELETE =================

    @Override
    @Transactional
    public void deleteUser(Long id) {

        checkAdminAccess();

        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        userRepository.delete(user);
    }

    // ================= OTHER METHODS =================

    @Override
    public List<UserDTO> getUsersByRole(User.UserRole role) {
        return userRepository.findByRole(role).stream()
                .map(user -> modelMapper.map(user, UserDTO.class))
                .collect(Collectors.toList());
    }

    @Override
    public List<UserDTO> getUsersByRoleAndSchool(User.UserRole role, String school) {
        return userRepository.findByRoleAndSchool(role, school).stream()
                .map(user -> modelMapper.map(user, UserDTO.class))
                .collect(Collectors.toList());
    }

    @Override
    public List<UserDTO> searchUsers(User.UserRole role, String search) {
        return userRepository.searchUsersByRole(role, search).stream()
                .map(user -> modelMapper.map(user, UserDTO.class))
                .collect(Collectors.toList());
    }

    @Override
    public List<String> getAllSchools() {
        return userRepository.findAllSchools();
    }

    // ================= PASSWORD =================

    @Override
    @Transactional
    public String resetPassword(Long id, PasswordResetDTO dto) {

        checkAdminAccess();

        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        user.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        user.setUpdatedBy(getCurrentUsername());

        userRepository.save(user);

        return dto.getNewPassword();
    }

    // ================= REGISTER =================

    @Override
    @Transactional
    public User registerUser(RegisterRequest request) {

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email already exists");
        }

        // ✅ FIXED: registerUser is called from AuthController (public endpoint)
        // so getCurrentUsername() would fail. Use a safe fallback.
        String createdBy = "system";
        try {
            createdBy = getCurrentUsername();
        } catch (Exception ignored) {}

        User user = modelMapper.map(request, User.class);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setCreatedBy(createdBy);
        user.setUpdatedBy(createdBy);

        return userRepository.save(user);
    }

    @Override
    public User findByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    // ================= HELPERS =================

    private void validateRoleSpecificFields(UserCreateDTO dto) {
        switch (dto.getRole()) {
            case STUDENT:
                if (dto.getClassName() == null || dto.getSchool() == null) {
                    throw new BadRequestException("Student requires class & school");
                }
                break;

            case SCHOOL_ADMIN:
                if (dto.getSchool() == null) {
                    throw new BadRequestException("School required");
                }
                break;

            case PSYCHOLOGIST:
                if (dto.getLicense() == null) {
                    throw new BadRequestException("License required");
                }
                break;

            case CONTENT_ADMIN:
                if (dto.getDepartment() == null) {
                    throw new BadRequestException("Department required");
                }
                break;
        }
    }

    private void updateRoleSpecificFields(User user, UserUpdateDTO dto) {
        if (dto.getClassName() != null) user.setClassName(dto.getClassName());
        if (dto.getSchool() != null) user.setSchool(dto.getSchool());
        if (dto.getParentName() != null) user.setParentName(dto.getParentName());
        if (dto.getPhoneNumber() != null) user.setPhoneNumber(dto.getPhoneNumber());
        if (dto.getDateOfBirth() != null) user.setDateOfBirth(dto.getDateOfBirth());
        if (dto.getAddress() != null) user.setAddress(dto.getAddress());
        if (dto.getBloodGroup() != null) user.setBloodGroup(dto.getBloodGroup());
        if (dto.getEmergencyContact() != null) user.setEmergencyContact(dto.getEmergencyContact());
        if (dto.getLicense() != null) user.setLicense(dto.getLicense());
        if (dto.getDepartment() != null) user.setDepartment(dto.getDepartment());
    }
}