package com.mjav.rubberband.config;

import com.mjav.rubberband.entity.User;
import com.mjav.rubberband.enums.UserRole;
import com.mjav.rubberband.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class LocalDataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final boolean seedLocalUsers;
    private final String adminPassword;

    public LocalDataSeeder(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            @Value("${mjav.seed.local-users:false}") boolean seedLocalUsers,
            @Value("${mjav.seed.admin-password:}") String adminPassword) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.seedLocalUsers = seedLocalUsers;
        this.adminPassword = adminPassword;
    }

    @Override
    public void run(String... args) {
        if (!seedLocalUsers) {
            return;
        }

        if (adminPassword == null || adminPassword.isBlank()) {
            throw new IllegalStateException("MJAV_ADMIN_PASSWORD is required when local user seeding is enabled");
        }

        if (userRepository.existsByEmail("admin@mjav.ca")) {
            return;
        }

        User adminUser = new User(
                "MJAV Admin",
                "admin@mjav.ca",
                passwordEncoder.encode(adminPassword),
                UserRole.ADMIN);

        userRepository.save(adminUser);
    }
}
