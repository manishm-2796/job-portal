package com.jobportal.dto;

/**
 * JWT authentication response returned upon successful registration or login.
 */
public record AuthResponse(
        String token,
        String tokenType,
        long expiresInMs,
        UserResponse user
) {
}
