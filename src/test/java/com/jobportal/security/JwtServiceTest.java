package com.jobportal.security;

import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtServiceTest {

    private static final String TEST_SECRET = "404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970";

    @Test
    void shouldGenerateAndValidateToken() {
        JwtService jwtService = new JwtService(TEST_SECRET, 60_000L);
        UserDetails user = new User(
                "manish@example.com",
                "encoded",
                List.of(new SimpleGrantedAuthority("ROLE_JOB_SEEKER"))
        );

        String token = jwtService.generateToken(user);

        assertThat(jwtService.extractUsername(token)).isEqualTo("manish@example.com");
        assertThat(jwtService.isTokenValid(token, user)).isTrue();
    }

    @Test
    void shouldRejectExpiredOrTamperedToken() {
        JwtService expiredJwtService = new JwtService(TEST_SECRET, -1_000L);
        UserDetails user = new User(
                "manish@example.com",
                "encoded",
                List.of(new SimpleGrantedAuthority("ROLE_JOB_SEEKER"))
        );

        String expiredToken = expiredJwtService.generateToken(user);
        assertThatThrownBy(() -> expiredJwtService.isTokenValid(expiredToken, user))
                .isInstanceOf(JwtException.class);

        JwtService validJwtService = new JwtService(TEST_SECRET, 60_000L);
        String validToken = validJwtService.generateToken(user);
        String tamperedToken = validToken.substring(0, validToken.length() - 4) + "abcd";
        assertThatThrownBy(() -> validJwtService.extractUsername(tamperedToken))
                .isInstanceOf(JwtException.class);
    }
}
