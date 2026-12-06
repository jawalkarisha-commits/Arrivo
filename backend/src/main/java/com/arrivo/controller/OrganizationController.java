
package com.arrivo.controller;

import com.arrivo.entity.Organization;
import com.arrivo.service.OrganizationService;
import org.springframework.web.bind.annotation.*;
import com.arrivo.entity.User;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/organizations")
@CrossOrigin(origins = "http://localhost:5173")
public class OrganizationController {

    private final OrganizationService organizationService;

    public OrganizationController(OrganizationService organizationService) {
        this.organizationService = organizationService;
    }

    // Register a new organization
    @PostMapping
    public Organization createOrganization(
            @RequestBody Organization organization) {
        return organizationService.createOrganization(organization);
    }

    @PostMapping("/with-admin")
    public Organization createOrganizationWithAdmin(
            @RequestBody Map<String, Object> request) {
        Map<String, Object> organizationRequest =
                (Map<String, Object>) request.get("organization");
        Map<String, Object> adminRequest =
                (Map<String, Object>) request.get("admin");

        Organization organization = new Organization();
        organization.setOrganizationName(
                (String) organizationRequest.get("organizationName"));
        organization.setOrganizationEmail(
                (String) organizationRequest.get("organizationEmail"));
        organization.setContactPhone(
                (String) organizationRequest.get("contactPhone"));
        organization.setOrganizationType(
                (String) organizationRequest.getOrDefault(
                        "organizationType", "RESIDENTIAL_SOCIETY"));
        organization.setAddress(
                (String) organizationRequest.get("address"));
        organization.setCity(
                (String) organizationRequest.get("city"));
        organization.setState(
                (String) organizationRequest.get("state"));
        organization.setPincode(
                (String) organizationRequest.get("pincode"));

        User admin = new User();
        admin.setFullName((String) adminRequest.get("fullName"));
        admin.setEmail((String) adminRequest.get("email"));
        admin.setPhone((String) adminRequest.get("phone"));
        admin.setPassword((String) adminRequest.get("password"));
        admin.setStatus("ACTIVE");

        return organizationService.createOrganizationWithAdmin(
                organization, admin);
    }

    // Get all organizations
    @GetMapping
    public List<Organization> getAllOrganizations() {
        return organizationService.getAllOrganizations();
    }

    // Get organization by ID
    @GetMapping("/{id}")
    public Organization getOrganizationById(@PathVariable Long id) {
        return organizationService.getOrganizationById(id);
    }

    // Update organization status
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public Organization updateOrganizationStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        return organizationService.updateOrganizationStatus(id, status);
    }
}
