package com.heraim.sleepify.service.impl;

import com.heraim.sleepify.dto.AuthResponse;
import com.heraim.sleepify.dto.LoginRequest;
import com.heraim.sleepify.dto.RefreshTokenRequest;
import com.heraim.sleepify.dto.RegisterRequest;
import com.heraim.sleepify.entity.User;
import com.heraim.sleepify.exception.DuplicateEmailException;
import com.heraim.sleepify.exception.InvalidCredentialsException;
import com.heraim.sleepify.exception.JwtExpiredException;
import com.heraim.sleepify.exception.ResourceNotFoundException;
import com.heraim.sleepify.repository.UserRepository;
import com.heraim.sleepify.security.JwtUtils;
import com.heraim.sleepify.service.AuthService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * Implementation of AuthService handling registration, login, token refresh, and logout.
 */
@Service
public class AuthServiceImpl implements AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthServiceImpl.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;

    public AuthServiceImpl(UserRepository userRepository,
                           PasswordEncoder passwordEncoder,
                           JwtUtils jwtUtils) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtils = jwtUtils;
    }

    /**
     * Registers a new user account.
     *
     * @param request the registration request
     * @return AuthResponse with JWT tokens
     */
    @Override
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new DuplicateEmailException("Email already in use: " + request.email());
        }

        User user = User.builder()
                .email(request.email())
                .username(request.username())
                .passwordHash(passwordEncoder.encode(request.password()))
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        userRepository.save(user);
        log.info("Registered new user: {}", request.email());

        return issueTokens(user);
    }

    /**
     * Authenticates a user and returns JWT tokens.
     *
     * @param request the login request
     * @return AuthResponse with JWT tokens
     */
    @Override
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new InvalidCredentialsException("Invalid email or password"));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new InvalidCredentialsException("Invalid email or password");
        }

        log.info("User logged in: {}", request.email());
        return issueTokens(user);
    }

    /**
     * Refreshes the access token using a valid refresh token.
     *
     * @param request the refresh token request
     * @return AuthResponse with new tokens
     */
    @Override
    public AuthResponse refresh(RefreshTokenRequest request) {
        String token = request.refreshToken();

        if (!jwtUtils.isTokenValid(token)) {
            throw new JwtExpiredException("Invalid or expired refresh token");
        }

        String email = jwtUtils.extractEmail(token);
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (user.getRefreshTokenHash() == null ||
                !passwordEncoder.matches(token, user.getRefreshTokenHash())) {
            throw new InvalidCredentialsException("Refresh token mismatch");
        }

        log.info("Refreshed tokens for user: {}", email);
        return issueTokens(user);
    }

    /**
     * Invalidates the refresh token for the given user.
     *
     * @param email the user's email
     */
    @Override
    public void logout(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        user.setRefreshTokenHash(null);
        userRepository.save(user);
        log.info("User logged out: {}", email);
    }

    private AuthResponse issueTokens(User user) {
        String accessToken = jwtUtils.generateAccessToken(user.getEmail());
        String refreshToken = jwtUtils.generateRefreshToken(user.getEmail());

        user.setRefreshTokenHash(passwordEncoder.encode(refreshToken));
        userRepository.save(user);

        return new AuthResponse(accessToken, refreshToken, jwtUtils.getAccessTokenExpirySeconds());
    }
}
