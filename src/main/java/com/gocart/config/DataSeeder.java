package com.gocart.config;

import com.gocart.model.User;
import com.gocart.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (!userRepository.existsByEmail("admin@gocart.com")) {
            User admin = User.builder()
                    .name("GoCart Admin").email("admin@gocart.com")
                    .password(passwordEncoder.encode("admin@123"))
                    .phone("9999999999").role(User.Role.ADMIN).build();
            userRepository.save(admin);
            log.info("✅ Default admin created: admin@gocart.com / admin@123");
        }
    }
}
