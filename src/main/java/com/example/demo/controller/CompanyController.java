package com.example.demo.controller;

import com.example.demo.dto.CompanyDTO;
import com.example.demo.model.Company;
import com.example.demo.repository.CompanyRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/companies")
public class CompanyController {

    private final CompanyRepository companyRepository;

    public CompanyController(CompanyRepository companyRepository) {
        this.companyRepository = companyRepository;
    }

    @GetMapping
    public ResponseEntity<List<CompanyDTO>> getAllCompanies() {
        List<CompanyDTO> companies = companyRepository.findAll().stream()
                .filter(Company::isActive)
                .map(c -> new CompanyDTO(c.getId(), c.getName(), c.getSlug(), c.isActive()))
                .collect(Collectors.toList());
        return ResponseEntity.ok(companies);
    }
}
