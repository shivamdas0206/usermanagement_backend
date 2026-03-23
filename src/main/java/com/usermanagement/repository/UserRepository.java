package com.usermanagement.repository;

import com.usermanagement.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    // ✅ AUTH
    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    // ================= BASIC METHODS (FIXED ERROR) =================

    // ✅ REQUIRED (this was missing → causing your error)
    List<User> findBySchool(String school);

    // ✅ REQUIRED (used in service)
    List<User> findByRole(User.UserRole role);

    // ✅ REQUIRED (used in service)
    List<User> findByRoleAndSchool(User.UserRole role, String school);


    // ================= SECURE FILTERED METHODS =================

    @Query("SELECT u FROM User u WHERE u.role <> 'SUPER_ADMIN'")
    List<User> findAllNonSuperAdmin();

    @Query("SELECT u FROM User u WHERE u.role = :role AND u.role <> 'SUPER_ADMIN'")
    List<User> findByRoleExcludingSuperAdmin(@Param("role") User.UserRole role);

    @Query("SELECT u FROM User u WHERE u.role = :role AND u.school = :school AND u.role <> 'SUPER_ADMIN'")
    List<User> findByRoleAndSchoolExcludingSuperAdmin(
            @Param("role") User.UserRole role,
            @Param("school") String school
    );

    // ✅ BETTER VERSION (for SCHOOL_ADMIN use-case)
    @Query("SELECT u FROM User u WHERE u.school = :school AND u.role <> 'SUPER_ADMIN'")
    List<User> findBySchoolExcludingSuperAdmin(@Param("school") String school);


    // ================= SEARCH =================

    @Query("SELECT u FROM User u WHERE u.role = :role AND u.role <> 'SUPER_ADMIN' AND " +
            "(LOWER(u.name) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(u.email) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(u.school) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(u.parentName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "u.phoneNumber LIKE CONCAT('%', :search, '%'))")
    List<User> searchUsersByRole(
            @Param("role") User.UserRole role,
            @Param("search") String search
    );

    // ================= SCHOOLS =================

    @Query("SELECT DISTINCT u.school FROM User u WHERE u.role = 'STUDENT' AND u.school IS NOT NULL")
    List<String> findAllSchools();
}