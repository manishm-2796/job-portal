package com.jobportal.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jobportal.config.SecurityConfig;
import com.jobportal.dto.ApplicationRequest;
import com.jobportal.dto.ApplicationResponse;
import com.jobportal.dto.AuthResponse;
import com.jobportal.dto.JobRequest;
import com.jobportal.dto.JobResponse;
import com.jobportal.dto.RegisterRequest;
import com.jobportal.dto.UserResponse;
import com.jobportal.entity.ApplicationStatus;
import com.jobportal.entity.JobType;
import com.jobportal.entity.RoleName;
import com.jobportal.security.JwtService;
import com.jobportal.security.RestAuthenticationEntryPoint;
import com.jobportal.service.ApplicationService;
import com.jobportal.service.AuthService;
import com.jobportal.service.JobService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest({AuthController.class, JobController.class, ApplicationController.class})
@Import({SecurityConfig.class, RestAuthenticationEntryPoint.class})
class ControllerSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AuthService authService;

    @MockBean
    private JobService jobService;

    @MockBean
    private ApplicationService applicationService;

    @MockBean
    private JwtService jwtService;

    @MockBean
    private UserDetailsService userDetailsService;

    @Test
    void registerShouldReturnCreatedAndAuthMeShouldRequireAuth() throws Exception {
        AuthResponse authResponse = new AuthResponse(
                "sample.jwt.token",
                "Bearer",
                86400000L,
                new UserResponse(1L, "Manish", "manish@example.com", null, RoleName.ROLE_JOB_SEEKER, true, LocalDateTime.now())
        );
        when(authService.register(any(RegisterRequest.class))).thenReturn(authResponse);

        RegisterRequest request = new RegisterRequest("Manish", "manish@example.com", "password123", null, null);
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").value("sample.jwt.token"))
                .andExpect(jsonPath("$.user.email").value("manish@example.com"));

        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void getJobsShouldBePublicAndCreateJobShouldEnforceRecruiterRole() throws Exception {
        when(jobService.getActiveJobs(null, null)).thenReturn(List.of());

        mockMvc.perform(get("/api/jobs"))
                .andExpect(status().isOk());

        JobRequest jobRequest = new JobRequest(
                "Java Engineer", "Build APIs", "Remote", JobType.FULL_TIME,
                new BigDecimal("90000"), new BigDecimal("120000"), true, null, 1L
        );

        mockMvc.perform(post("/api/jobs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(jobRequest)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "seeker@example.com", roles = "JOB_SEEKER")
    void jobSeekerCannotCreateJobButCanApply() throws Exception {
        JobRequest jobRequest = new JobRequest(
                "Java Engineer", "Build APIs", "Remote", JobType.FULL_TIME,
                null, null, true, null, 1L
        );

        mockMvc.perform(post("/api/jobs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(jobRequest)))
                .andExpect(status().isForbidden());

        ApplicationResponse appResponse = new ApplicationResponse(
                1L, ApplicationStatus.APPLIED, "Interested", "https://example.com/cv.pdf",
                10L, "Java Engineer", "Acme", 2L, "Seeker", "seeker@example.com",
                LocalDateTime.now(), LocalDateTime.now()
        );
        when(applicationService.apply(any(ApplicationRequest.class), eq("seeker@example.com")))
                .thenReturn(appResponse);

        mockMvc.perform(post("/api/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ApplicationRequest(10L, "Interested", "https://example.com/cv.pdf"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("APPLIED"));
    }

    @Test
    @WithMockUser(username = "recruiter@example.com", roles = "RECRUITER")
    void recruiterCanCreateJob() throws Exception {
        JobRequest jobRequest = new JobRequest(
                "Java Engineer", "Build APIs", "Remote", JobType.FULL_TIME,
                null, null, true, null, 1L
        );
        JobResponse jobResponse = new JobResponse(
                10L, "Java Engineer", "Build APIs", "Remote", JobType.FULL_TIME,
                null, null, true, null, 1L, "Acme", LocalDateTime.now(), LocalDateTime.now()
        );
        when(jobService.createJob(any(JobRequest.class))).thenReturn(jobResponse);

        mockMvc.perform(post("/api/jobs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(jobRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Java Engineer"));
    }
}
