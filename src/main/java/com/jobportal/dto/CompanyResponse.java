package com.jobportal.dto;

import java.time.LocalDateTime;

/**
 * Company details returned by company endpoints.
 */
public record CompanyResponse(
        Long id,
        String name,
        String description,
        String website,
        String location,
        String industry,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
