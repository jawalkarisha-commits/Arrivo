
package com.arrivo.repository;

import com.arrivo.entity.Parcel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ParcelRepository extends JpaRepository<Parcel, Long> {

    Optional<Parcel> findByTrackingNumber(String trackingNumber);

    List<Parcel> findByStatus(String status);

    List<Parcel> findByResidentId(Long residentId);

    List<Parcel> findByOrganizationId(Long organizationId);

    List<Parcel> findByResidentIdAndStatus(Long residentId, String status);

    boolean existsByTrackingNumber(String trackingNumber);
}
