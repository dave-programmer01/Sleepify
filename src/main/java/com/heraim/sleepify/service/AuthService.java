package com.heraim.sleepify.service;

import com.heraim.sleepify.dto.AuthResponse;
import com.heraim.sleepify.dto.LoginRequest;
import com.heraim.sleepify.dto.RefreshTokenRequest;
import com.heraim.sleepify.dto.RegisterRequest;

/**
 * Service interface for authentication operations.
 */
public interface AuthService {

    /**
     * Registers a new user account.
     *
     * @param request the registration request containing username, email, and password
     * @return AuthResponse with access and refresh tokens
     */
    AuthResponse register(RegisterRequest request);

    /**
     * Authenticates a user and returns JWT tokens.
     *
     * @param request the login request containing email and password
     * @return AuthResponse with access and refresh tokens
     */
    AuthResponse login(LoginRequest request);

    /**
     * Refreshes the access token using a valid refresh token.
     *
     * @param request the refresh token request
     * @return AuthResponse with new access and refresh tokens
     */
    AuthResponse refresh(RefreshTokenRequest request);

    /**
     * Invalidates the refresh token for the authenticated user.
     *
     * @param email the email of the authenticated user
     */
    void logout(String email);
}
