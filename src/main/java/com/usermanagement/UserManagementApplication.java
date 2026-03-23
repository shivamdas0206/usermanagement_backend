package com.usermanagement;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@SpringBootApplication
public class UserManagementApplication {

    public static void main(String[] args) {
        // Generate hash BEFORE starting app
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String hash = encoder.encode("123");
        System.out.println("====================================");
        System.out.println("PASSWORD HASH FOR '123':");
        System.out.println(hash);
        System.out.println("====================================");

        SpringApplication.run(UserManagementApplication.class, args);
        System.out.println("✅ Application started on http://localhost:8080");
    }
}