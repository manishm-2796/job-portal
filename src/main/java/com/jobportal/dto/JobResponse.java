package com.jobportal.dto;

import com.jobportal.entity.JobType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Job posting details returned by job endpoints.
 */
public record JobResponse(
        Long id,
        String title,
        String description,
        String location,
        JobType jobType,
        BigDecimal minSalary,
        BigDecimal maxSalary,
        boolean active,
        LocalDate applicationDeadline,
        Long companyId,
        String companyName,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
