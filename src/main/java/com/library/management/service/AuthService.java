package com.library.management.service;

import com.library.management.dto.request.LoginRequest;
import com.library.management.dto.request.SignupRequest;
import com.library.management.dto.response.AuthResponse;
import com.library.management.entity.User;
import com.library.management.repository.UserRepository;
import com.library.management.security.JwtUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserDetailsService userDetailsService;

    @Autowired
    private AuditService auditService;

    @Transactional
    public AuthResponse signup(SignupRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(request.getRole());
        user.setStatus(User.UserStatus.ACTIVE);

        user = userRepository.save(user);

        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getEmail());
        String token = jwtUtil.generateToken(userDetails, user.getRole().name());

        auditService.logAction("USER_CREATED", user.getEmail(), 
                "New user registered: " + user.getEmail(), "USER", user.getId());

        logger.info("User registered successfully: {}", user.getEmail());

        return new AuthResponse(token, user.getEmail(), user.getRole().name(), "User registered successfully");
    }

    public AuthResponse login(LoginRequest request) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));

            UserDetails userDetails = userDetailsService.loadUserByUsername(request.getEmail());
            User user = userRepository.findByEmail(request.getEmail())
                    .orElseThrow(() -> new RuntimeException("User not found"));

            if (user.getStatus() != User.UserStatus.ACTIVE) {
                throw new RuntimeException("User account is not active");
            }

            String token = jwtUtil.generateToken(userDetails, user.getRole().name());

            auditService.logAction("USER_LOGIN", user.getEmail(), 
                    "User logged in: " + user.getEmail(), "USER", user.getId());

            logger.info("User logged in successfully: {}", user.getEmail());

            return new AuthResponse(token, user.getEmail(), user.getRole().name(), "Login successful");
        } catch (Exception e) {
            logger.error("Login failed for email: {}", request.getEmail(), e);
            throw new RuntimeException("Invalid email or password");
        }
    }
}
