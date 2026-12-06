
package com.arrivo.repository;

import com.arrivo.entity.Organization;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OrganizationRepository
        extends JpaRepository<Organization, Long> {

    Optional<Organization> findByOrganizationEmail(String organizationEmail);

    boolean existsByOrganizationEmail(String organizationEmail);
    boolean existsByOrganizationEmailIgnoreCase(String organizationEmail);

    Optional<Organization> findByContactPhone(String contactPhone);
}
