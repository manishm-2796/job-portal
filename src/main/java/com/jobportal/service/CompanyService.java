package com.jobportal.service;

import com.jobportal.dto.CompanyRequest;
import com.jobportal.dto.CompanyResponse;
import com.jobportal.entity.Company;
import com.jobportal.exception.DuplicateResourceException;
import com.jobportal.exception.ResourceNotFoundException;
import com.jobportal.repository.CompanyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Manages company profiles and queries.
 */
@Service
@RequiredArgsConstructor
public class CompanyService {

    private final CompanyRepository companyRepository;

    @Transactional
    public CompanyResponse createCompany(CompanyRequest request) {
        String name = request.name().trim();
        if (companyRepository.existsByNameIgnoreCase(name)) {
            throw new DuplicateResourceException("Company already exists with name: " + name);
        }

        Company company = Company.builder()
                .name(name)
                .description(request.description())
                .website(request.website())
                .location(request.location().trim())
                .industry(request.industry())
                .build();

        return toCompanyResponse(companyRepository.save(company));
    }

    @Transactional(readOnly = true)
    public List<CompanyResponse> getCompanies(String location) {
        List<Company> companies = (location != null && !location.isBlank())
                ? companyRepository.findByLocationContainingIgnoreCase(location.trim())
                : companyRepository.findAll();
        return companies.stream().map(this::toCompanyResponse).toList();
    }

    @Transactional(readOnly = true)
    public CompanyResponse getCompanyById(Long id) {
        return toCompanyResponse(findCompanyOrThrow(id));
    }

    @Transactional
    public CompanyResponse updateCompany(Long id, CompanyRequest request) {
        Company company = findCompanyOrThrow(id);
        String newName = request.name().trim();
        if (!company.getName().equalsIgnoreCase(newName) && companyRepository.existsByNameIgnoreCase(newName)) {
            throw new DuplicateResourceException("Company already exists with name: " + newName);
        }

        company.setName(newName);
        company.setDescription(request.description());
        company.setWebsite(request.website());
        company.setLocation(request.location().trim());
        company.setIndustry(request.industry());

        return toCompanyResponse(companyRepository.save(company));
    }

    @Transactional
    public void deleteCompany(Long id) {
        Company company = findCompanyOrThrow(id);
        companyRepository.delete(company);
    }

    private Company findCompanyOrThrow(Long id) {
        return companyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found with id: " + id));
    }

    private CompanyResponse toCompanyResponse(Company company) {
        return new CompanyResponse(
                company.getId(),
                company.getName(),
                company.getDescription(),
                company.getWebsite(),
                company.getLocation(),
                company.getIndustry(),
                company.getCreatedAt(),
                company.getUpdatedAt()
        );
    }
}
