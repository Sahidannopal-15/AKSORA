package com.aksora.user;

import com.aksora.admin.Admin;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdminSeeder implements CommandLineRunner {
    private final UserRepository repository;
    private final PasswordEncoder encoder;
    private final String email;
    private final String password;

    public AdminSeeder(UserRepository repository, PasswordEncoder encoder,
                       @Value("${ADMIN_EMAIL:}") String email,
                       @Value("${ADMIN_PASSWORD:}") String password) {
        this.repository = repository;
        this.encoder = encoder;
        this.email = email;
        this.password = password;
    }

    @Override
    public void run(String... args) {
        if (email.isBlank() || password.isBlank()
                || repository.existsByEmail(User.normalisasiEmail(email))) {
            return;
        }
        repository.save(new Admin("Admin", email, encoder.encode(password)));
    }
}
