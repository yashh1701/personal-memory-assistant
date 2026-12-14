package com.memoryassistant.service;

import com.memoryassistant.dto.RegisterRequestDto;
import com.memoryassistant.entity.User;
import com.memoryassistant.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RegistrationService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public void register(RegisterRequestDto request) {

        // Check if username already exists
        if (userRepository.findByUsername(request.username()).isPresent()) {
            throw new IllegalArgumentException("Username already exists");
        }

        // Check if email already exists
        if (userRepository.findByEmail(request.email()).isPresent()) {
            throw new IllegalArgumentException("Email already exists");
        }

        // BCrypt password encoding
        String encodedPassword = passwordEncoder.encode(request.password());
        User user = new User();

        user.setUsername(request.username());
        user.setEmail(request.email());
        user.setPassword(encodedPassword);

        userRepository.save(user);

    }

}
