package com.jobportal.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents an employer or organization that posts job openings.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = false)
@ToString(exclude = {"jobs"})
@Entity
@Table(name = "companies")
public class Company extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @NotBlank(message = "Company name is required")
    @Size(min = 2, max = 150, message = "Company name must be between 2 and 150 characters")
    @Column(nullable = false, unique = true, length = 150)
    private String name;

    @Size(max = 2000, message = "Description must not exceed 2000 characters")
    @Column(length = 2000)
    private String description;

    @Size(max = 255, message = "Website URL must not exceed 255 characters")
    @Column(length = 255)
    private String website;

    @NotBlank(message = "Company location is required")
    @Size(max = 150, message = "Location must not exceed 150 characters")
    @Column(nullable = false, length = 150)
    private String location;

    @Size(max = 100, message = "Industry must not exceed 100 characters")
    @Column(length = 100)
    private String industry;

    @Builder.Default
    @OneToMany(mappedBy = "company", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Job> jobs = new ArrayList<>();

    /**
     * Associates a job posting with this company and keeps both sides synchronized.
     */
    public void addJob(Job job) {
        jobs.add(job);
        job.setCompany(this);
    }

    /**
     * Detaches a job posting from this company and keeps both sides synchronized.
     */
    public void removeJob(Job job) {
        jobs.remove(job);
        job.setCompany(null);
    }
}
