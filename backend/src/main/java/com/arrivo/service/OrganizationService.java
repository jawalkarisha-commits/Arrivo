
package com.arrivo.service;

import com.arrivo.entity.Organization;
import com.arrivo.repository.OrganizationRepository;
import com.arrivo.entity.User;
import com.arrivo.repository.UserRepository;
import com.arrivo.service.UserService;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OrganizationService {

    private final OrganizationRepository organizationRepository;
    private final UserRepository userRepository;
    private final UserService userService;

    public OrganizationService(
            OrganizationRepository organizationRepository,
            UserRepository userRepository,
            UserService userService) {
        this.organizationRepository = organizationRepository;
        this.userRepository = userRepository;
        this.userService = userService;
    }

    // Register a new organization
    public Organization createOrganization(Organization organization) {
        if (organization.getOrganizationEmail() != null) {
            organization.setOrganizationEmail(
                    organization.getOrganizationEmail().trim().toLowerCase());
        }

        if (organizationRepository.existsByOrganizationEmailIgnoreCase(
                organization.getOrganizationEmail())) {
            throw new RuntimeException("Organization email already exists");
        }

        if (organizationRepository.findByContactPhone(
                organization.getContactPhone()).isPresent()) {
            throw new RuntimeException("Contact phone already exists");
        }

        organization.setStatus("PENDING");

        return organizationRepository.save(organization);
    }

    // Get all organizations
    public List<Organization> getAllOrganizations() {
        return organizationRepository.findAll();
    }

    // Get organization by ID
    public Organization getOrganizationById(Long id) {
        return organizationRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Organization not found"));
    }

    @Transactional
    public Organization createOrganizationWithAdmin(
            Organization organization,
            User admin) {
        if (organization.getOrganizationName() == null
                || organization.getOrganizationName().isBlank()
                || organization.getContactPhone() == null
                || organization.getContactPhone().isBlank()
                || organization.getOrganizationType() == null
                || organization.getOrganizationType().isBlank()
                || organization.getAddress() == null
                || organization.getAddress().isBlank()) {
            throw new RuntimeException(
                    "Organization name, phone, type, and address are required");
        }
        organization.setOrganizationName(
                organization.getOrganizationName().trim());
        organization.setContactPhone(
                organization.getContactPhone().trim());
        organization.setAddress(organization.getAddress().trim());
        if (organization.getCity() != null) {
            organization.setCity(organization.getCity().trim());
        }
        if (organization.getState() != null) {
            organization.setState(organization.getState().trim());
        }
        if (organization.getPincode() != null) {
            organization.setPincode(organization.getPincode().trim());
        }

        if (organization.getOrganizationEmail() != null) {
            organization.setOrganizationEmail(
                    organization.getOrganizationEmail()
                            .trim()
                            .toLowerCase());
        }
        if (organization.getOrganizationEmail() == null
                || organization.getOrganizationEmail().isBlank()) {
            throw new RuntimeException(
                    "Organization email is required");
        }

        if (organizationRepository.existsByOrganizationEmailIgnoreCase(
                organization.getOrganizationEmail())) {
            throw new RuntimeException(
                    "Organization email is already registered");
        }
        if (organizationRepository.findByContactPhone(
                organization.getContactPhone()).isPresent()) {
            throw new RuntimeException(
                    "Organization phone number is already registered");
        }

        if (admin.getEmail() != null) {
            admin.setEmail(admin.getEmail().trim().toLowerCase());
        }
        if (admin.getPhone() != null) {
            admin.setPhone(admin.getPhone().trim());
        }

        if (admin.getEmail() == null || admin.getEmail().isBlank()) {
            throw new RuntimeException("Admin email is required");
        }
        if (admin.getPhone() == null || admin.getPhone().isBlank()) {
            throw new RuntimeException("Admin phone number is required");
        }
        if (userRepository.existsByEmailIgnoreCase(admin.getEmail())) {
            throw new RuntimeException(
                    "Admin email is already registered");
        }
        if (userRepository.existsByPhone(admin.getPhone())) {
            throw new RuntimeException(
                    "Admin phone number is already registered");
        }

        organization.setStatus("PENDING");
        Organization savedOrganization =
                organizationRepository.save(organization);

        admin.setRole("ADMIN");
        userService.registerUser(
                admin,
                savedOrganization.getId());

        return savedOrganization;
    }

    // Update organization status
    public Organization updateOrganizationStatus(Long id, String status) {

        Organization organization = getOrganizationById(id);

        organization.setStatus(status);

        return organizationRepository.save(organization);
    }
}
