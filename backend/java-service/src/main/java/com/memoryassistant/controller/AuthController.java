package com.memoryassistant.controller;

import com.memoryassistant.dto.AuthResponseDto;
import com.memoryassistant.dto.LoginRequestDto;
import com.memoryassistant.service.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    @PostMapping("/login")
    public AuthResponseDto login(@RequestBody LoginRequestDto request) {

        Authentication authentication = authenticationManager
                .authenticate(new UsernamePasswordAuthenticationToken(request.username(),request.password()));

        String token = jwtService.generateToken(authentication.getName());
        return new AuthResponseDto(token, "Bearer");
    }
}