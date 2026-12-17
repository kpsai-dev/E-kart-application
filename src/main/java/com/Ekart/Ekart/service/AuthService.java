package com.Ekart.Ekart.service;

import com.Ekart.Ekart.dto.LoginRequest;
import com.Ekart.Ekart.dto.LoginResponse;
import com.Ekart.Ekart.dto.RegisterRequest;
import com.Ekart.Ekart.dto.UserResponse;
import com.Ekart.Ekart.entity.Role;
import com.Ekart.Ekart.entity.User;
import com.Ekart.Ekart.repository.UserRepository;
import com.Ekart.Ekart.security.JwtService;
import lombok.RequiredArgsConstructor;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Transactional
    public UserResponse register(RegisterRequest request) {

        // 1. Check whether email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already registered");
        }

        // 2. Create User entity
        User user = new User();

        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setMobileNumber(request.getMobileNumber());

        // 3. Hash the password
        user.setPassword(
                passwordEncoder.encode(request.getPassword())
        );

        // 4. Never allow registration request to choose ADMIN
        user.setRole(Role.USER);

        // 5. Save user
        User savedUser = userRepository.save(user);

        // 6. Return safe response
        return new UserResponse(
                savedUser.getId(),
                savedUser.getUsername(),
                savedUser.getEmail(),
                savedUser.getMobileNumber(),
                savedUser.getRole()
        );
    }

    public LoginResponse login(LoginRequest request) {

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() ->
                        new org.springframework.security.authentication
                                .BadCredentialsException("Invalid email or password"));

        if (!passwordEncoder.matches(
                request.getPassword(), user.getPassword())) {
            throw new org.springframework.security.authentication
                    .BadCredentialsException("Invalid email or password");
        }

        String token = jwtService.generateToken(user.getEmail());

        return new LoginResponse(
                token,
                "Bearer",
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getRole()
        );
    }
}
