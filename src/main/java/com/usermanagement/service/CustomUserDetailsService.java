package com.usermanagement.service;

import com.usermanagement.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Custom UserDetailsService Implementation
 *
 * This is the bridge between Spring Security and our database.
 * Spring Security calls this service during authentication to:
 * 1. Find user by email (username)
 * 2. Get user's password (to compare with login attempt)
 * 3. Get user's authorities/roles (for authorization)
 *
 * Flow:
 * Login Request → AuthenticationManager → CustomUserDetailsService → Database
 *                                      ↓
 *                               User Entity (implements UserDetails)
 *                                      ↓
 *                               Password Comparison (BCrypt)
 *                                      ↓
 *                               Authentication Success/Failure
 */
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    /**
     * Load user by username (email in our case)
     *
     * Called by Spring Security during:
     * 1. Login - to verify password
     * 2. JWT validation - to get user details
     *
     * @param email User's email address
     * @return UserDetails (our User entity implements this)
     * @throws UsernameNotFoundException if user not found
     *
     * Example:
     * User tries to login with email "john@example.com"
     *   ↓
     * Spring Security calls loadUserByUsername("john@example.com")
     *   ↓
     * We search database for user with that email
     *   ↓
     * Return User entity (which has password, roles, etc.)
     *   ↓
     * Spring Security compares passwords
     */
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "User not found with email: " + email
                ));
    }
}