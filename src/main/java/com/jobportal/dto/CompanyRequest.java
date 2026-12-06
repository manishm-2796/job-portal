package com.jobportal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request payload for creating or updating a company profile.
 */
public record CompanyRequest(
        @NotBlank(message = "Company name is required")
        @Size(min = 2, max = 150, message = "Company name must be between 2 and 150 characters")
        String name,

        @Size(max = 2000, message = "Description must not exceed 2000 characters")
        String description,

        @Size(max = 255, message = "Website URL must not exceed 255 characters")
        String website,

        @NotBlank(message = "Company location is required")
        @Size(max = 150, message = "Location must not exceed 150 characters")
        String location,

        @Size(max = 100, message = "Industry must not exceed 100 characters")
        String industry
) {
}
