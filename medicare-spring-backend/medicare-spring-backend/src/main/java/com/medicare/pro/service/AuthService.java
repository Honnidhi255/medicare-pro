package com.medicare.pro.service;

import com.medicare.pro.dto.AuthDtos.*;
import com.medicare.pro.entity.User;
import com.medicare.pro.exception.ApiException;
import com.medicare.pro.repository.UserRepository;
import com.medicare.pro.security.JwtUtil;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    public AuthResponse register(RegisterRequest req) {
        if (req.name == null || req.email == null || req.password == null
                || req.name.isBlank() || req.email.isBlank() || req.password.isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "name, email, and password are required");
        }
        if (req.password.length() < 6) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Password must be at least 6 characters");
        }
        if (userRepository.existsByEmail(req.email)) {
            throw new ApiException(HttpStatus.CONFLICT, "An account with this email already exists");
        }

        User user = new User();
        user.setName(req.name);
        user.setEmail(req.email);
        user.setPassword(passwordEncoder.encode(req.password));
        user = userRepository.save(user);

        String token = jwtUtil.generateToken(user.getId().toString());
        return new AuthResponse(token, new UserResponse(user.getId().toString(), user.getName(), user.getEmail()));
    }

    public AuthResponse login(LoginRequest req) {
        if (req.email == null || req.password == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "email and password are required");
        }

        User user = userRepository.findByEmail(req.email)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));

        if (!passwordEncoder.matches(req.password, user.getPassword())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
        }

        String token = jwtUtil.generateToken(user.getId().toString());
        return new AuthResponse(token, new UserResponse(user.getId().toString(), user.getName(), user.getEmail()));
    }

    public UserResponse getCurrentUser(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));
        return new UserResponse(user.getId().toString(), user.getName(), user.getEmail());
    }
}
