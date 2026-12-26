package com.example.krikbuzz;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.*;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AdminSeeder {
    @Bean
    CommandLineRunner seedAdmin(UserRepository users, PasswordEncoder encoder,
            @Value("${app.admin-email}") String email, @Value("${app.admin-password}") String password) {
        return args -> {
            User u = users.findByEmail(email).orElseGet(User::new);
            u.email = email;
            u.name = "Admin";
            u.role = "admin";
            u.passwordHash = encoder.encode(password);
            users.save(u);
        };
    }
}
