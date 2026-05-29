package com.heraim.sleepify.service;

import com.heraim.sleepify.dto.AuthResponse;
import com.heraim.sleepify.dto.LoginRequest;
import com.heraim.sleepify.dto.RegisterRequest;
import com.heraim.sleepify.entity.User;
import com.heraim.sleepify.exception.DuplicateEmailException;
import com.heraim.sleepify.exception.InvalidCredentialsException;
import com.heraim.sleepify.repository.UserRepository;
import com.heraim.sleepify.security.JwtUtils;
import com.heraim.sleepify.service.impl.AuthServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtils jwtUtils;

    @InjectMocks
    private AuthServiceImpl authService;

    private RegisterRequest registerRequest;
    private LoginRequest loginRequest;

    @BeforeEach
    void setUp() {
        registerRequest = new RegisterRequest("sleeper99", "user@example.com", "StrongPass123!");
        loginRequest = new LoginRequest("user@example.com", "StrongPass123!");
    }

    @Test
    void register_success() {
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("hashedPassword");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));
        when(jwtUtils.generateAccessToken(anyString())).thenReturn("accessToken");
        when(jwtUtils.generateRefreshToken(anyString())).thenReturn("refreshToken");
        when(jwtUtils.getAccessTokenExpirySeconds()).thenReturn(900L);
        when(passwordEncoder.encode("refreshToken")).thenReturn("hashedRefresh");

        AuthResponse response = authService.register(registerRequest);

        assertThat(response.accessToken()).isEqualTo("accessToken");
        assertThat(response.refreshToken()).isEqualTo("refreshToken");
        assertThat(response.expiresIn()).isEqualTo(900L);
    }

    @Test
    void register_duplicateEmail_throwsDuplicateEmailException() {
        when(userRepository.existsByEmail(anyString())).thenReturn(true);

        assertThatThrownBy(() -> authService.register(registerRequest))
                .isInstanceOf(DuplicateEmailException.class)
                .hasMessageContaining("Email already in use");
    }

    @Test
    void login_success() {
        User user = User.builder()
                .id("1")
                .email("user@example.com")
                .username("sleeper99")
                .passwordHash("hashedPassword")
                .build();

        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(true);
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));
        when(jwtUtils.generateAccessToken(anyString())).thenReturn("accessToken");
        when(jwtUtils.generateRefreshToken(anyString())).thenReturn("refreshToken");
        when(jwtUtils.getAccessTokenExpirySeconds()).thenReturn(900L);
        when(passwordEncoder.encode(anyString())).thenReturn("hashedRefresh");

        AuthResponse response = authService.login(loginRequest);

        assertThat(response.accessToken()).isEqualTo("accessToken");
    }

    @Test
    void login_wrongPassword_throwsInvalidCredentialsException() {
        User user = User.builder()
                .id("1")
                .email("user@example.com")
                .passwordHash("hashedPassword")
                .build();

        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(false);

        assertThatThrownBy(() -> authService.login(loginRequest))
                .isInstanceOf(InvalidCredentialsException.class)
                .hasMessageContaining("Invalid email or password");
    }

    @Test
    void login_userNotFound_throwsInvalidCredentialsException() {
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login(loginRequest))
                .isInstanceOf(InvalidCredentialsException.class);
    }
}
