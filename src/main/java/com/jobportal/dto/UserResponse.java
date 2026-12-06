package com.jobportal.dto;

import com.jobportal.entity.RoleName;

import java.time.LocalDateTime;

/**
 * Public user profile returned by authentication and user endpoints.
 */
public record UserResponse(
        Long id,
        String fullName,
        String email,
        String phone,
        RoleName role,
        boolean enabled,
        LocalDateTime createdAt
) {
}
