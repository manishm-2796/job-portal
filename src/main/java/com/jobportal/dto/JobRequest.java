package com.jobportal.dto;

import com.jobportal.entity.JobType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Request payload for creating or updating a job posting.
 */
public record JobRequest(
        @NotBlank(message = "Job title is required")
        @Size(min = 2, max = 150, message = "Job title must be between 2 and 150 characters")
        String title,

        @NotBlank(message = "Job description is required")
        @Size(max = 5000, message = "Job description must not exceed 5000 characters")
        String description,

        @NotBlank(message = "Job location is required")
        @Size(max = 150, message = "Job location must not exceed 150 characters")
        String location,

        @NotNull(message = "Job type is required")
        JobType jobType,

        @DecimalMin(value = "0.0", inclusive = true, message = "Minimum salary must be non-negative")
        BigDecimal minSalary,

        @DecimalMin(value = "0.0", inclusive = true, message = "Maximum salary must be non-negative")
        BigDecimal maxSalary,

        Boolean active,

        LocalDate applicationDeadline,

        @NotNull(message = "Company ID is required")
        Long companyId
) {
}
