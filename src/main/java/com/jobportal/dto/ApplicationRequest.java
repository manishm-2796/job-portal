package com.jobportal.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Request payload for submitting a job application.
 */
public record ApplicationRequest(
        @NotNull(message = "Job ID is required")
        Long jobId,

        @Size(max = 3000, message = "Cover letter must not exceed 3000 characters")
        String coverLetter,

        @Size(max = 500, message = "Resume URL must not exceed 500 characters")
        String resumeUrl
) {
}
