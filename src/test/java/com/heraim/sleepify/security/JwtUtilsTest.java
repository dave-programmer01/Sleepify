package com.heraim.sleepify.security;

import com.heraim.sleepify.exception.JwtExpiredException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtUtilsTest {

    private JwtUtils jwtUtils;

    @BeforeEach
    void setUp() {
        jwtUtils = new JwtUtils();
        ReflectionTestUtils.setField(jwtUtils, "secret",
                "test-secret-key-that-is-long-enough-for-hs256-algorithm-minimum-32-chars");
        ReflectionTestUtils.setField(jwtUtils, "accessTokenExpiryMs", 900000L);
        ReflectionTestUtils.setField(jwtUtils, "refreshTokenExpiryMs", 604800000L);
    }

    @Test
    void generateAccessToken_returnsNonNullToken() {
        String token = jwtUtils.generateAccessToken("user@example.com");
        assertThat(token).isNotNull().isNotBlank();
    }

    @Test
    void generateRefreshToken_returnsNonNullToken() {
        String token = jwtUtils.generateRefreshToken("user@example.com");
        assertThat(token).isNotNull().isNotBlank();
    }

    @Test
    void extractEmail_returnsCorrectEmail() {
        String email = "user@example.com";
        String token = jwtUtils.generateAccessToken(email);
        assertThat(jwtUtils.extractEmail(token)).isEqualTo(email);
    }

    @Test
    void isTokenValid_validToken_returnsTrue() {
        String token = jwtUtils.generateAccessToken("user@example.com");
        assertThat(jwtUtils.isTokenValid(token)).isTrue();
    }

    @Test
    void isTokenValid_expiredToken_throwsJwtExpiredException() {
        JwtUtils expiredJwtUtils = new JwtUtils();
        ReflectionTestUtils.setField(expiredJwtUtils, "secret",
                "test-secret-key-that-is-long-enough-for-hs256-algorithm-minimum-32-chars");
        ReflectionTestUtils.setField(expiredJwtUtils, "accessTokenExpiryMs", -1000L);
        ReflectionTestUtils.setField(expiredJwtUtils, "refreshTokenExpiryMs", 604800000L);

        String expiredToken = expiredJwtUtils.generateAccessToken("user@example.com");

        assertThatThrownBy(() -> jwtUtils.isTokenValid(expiredToken))
                .isInstanceOf(JwtExpiredException.class)
                .hasMessageContaining("expired");
    }

    @Test
    void getAccessTokenExpirySeconds_returnsCorrectValue() {
        assertThat(jwtUtils.getAccessTokenExpirySeconds()).isEqualTo(900L);
    }
}
