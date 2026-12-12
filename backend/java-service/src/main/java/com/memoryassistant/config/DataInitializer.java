package com.memoryassistant.config;

import com.memoryassistant.entity.User;
import com.memoryassistant.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {

        if (userRepository.findByUsername("yash").isEmpty()) {

            User user = new User();
            user.setUsername("yash");
            user.setPassword(passwordEncoder.encode("password123"));

            userRepository.save(user);
        }
    }
}