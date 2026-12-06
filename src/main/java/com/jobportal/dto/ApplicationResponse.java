package com.jobportal.dto;

import com.jobportal.entity.ApplicationStatus;

import java.time.LocalDateTime;

/**
 * Job application details returned by application endpoints.
 */
public record ApplicationResponse(
        Long id,
        ApplicationStatus status,
        String coverLetter,
        String resumeUrl,
        Long jobId,
        String jobTitle,
        String companyName,
        Long applicantId,
        String applicantName,
        String applicantEmail,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
