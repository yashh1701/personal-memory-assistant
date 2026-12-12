package com.memoryassistant.service;

import com.memoryassistant.entity.User;
import com.memoryassistant.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/*
    SecurityContextHolder: Holds authentication information for the current execution context, normally the current request thread.
    Authentication: Represents the identity and authentication status.
    UserRepository: Retrieves the actual database entity.
    CurrentUserService: Bridges Spring Security identity and application-level user data.
*/
@Service
@RequiredArgsConstructor
public class CurrentUserService {

    private final UserRepository userRepository;

    public User getCurrentUser() {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated() || authentication instanceof AnonymousAuthenticationToken) {
            throw new AuthenticationCredentialsNotFoundException("No authenticated user found");
        }

        String username = authentication.getName();

        return userRepository.findByUsername(username).orElseThrow(() ->new UsernameNotFoundException("User not found: " + username));
    }
}