package com.intellishare.auth.service;

import com.intellishare.auth.dto.AuthResponse;
import com.intellishare.auth.dto.LoginRequest;
import com.intellishare.auth.dto.RegisterRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import com.intellishare.auth.dto.*;
import com.intellishare.auth.entity.User;
import com.intellishare.auth.repository.UserRepository;
import com.intellishare.common.exception.ResourceNotFoundException;
import com.intellishare.common.exception.UnauthorizedException;
import com.intellishare.common.role.Role;
import com.intellishare.security.JwtService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthResponse register(RegisterRequest request) {

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new UsernameNotFoundException("Email already exists");
        }

        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Role.OWNER)
                .build();

        userRepository.save(user);

        log.info("New user registered: email={}", user.getEmail());

        String token = jwtService.generateToken(user.getEmail());

        return buildAuthResponse(token, user);
    }

    public AuthResponse login(LoginRequest request) {

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new UnauthorizedException("Invalid credentials");
        }

        log.info("User logged in successfully: email={}", user.getEmail());

        String token = jwtService.generateToken(user.getEmail());

        return buildAuthResponse(token, user);
    }

    public User getCurrentUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not exist"));
    }

    private AuthResponse buildAuthResponse(String token, User user) {
        return AuthResponse.builder()
                .token(token)
                .email(user.getEmail())
                .name(user.getName())
                .role(user.getRole().name())
                .build();
    }
}