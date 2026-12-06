
package com.arrivo.service;

import com.arrivo.entity.Parcel;
import com.arrivo.entity.Organization;
import com.arrivo.entity.User;
import com.arrivo.repository.ParcelRepository;
import com.arrivo.repository.OrganizationRepository;
import com.arrivo.repository.UserRepository;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ParcelService {

    private final ParcelRepository parcelRepository;
    private final OrganizationRepository organizationRepository;
    private final UserRepository userRepository;

    public ParcelService(
            ParcelRepository parcelRepository,
            OrganizationRepository organizationRepository,
            UserRepository userRepository) {

        this.parcelRepository = parcelRepository;
        this.organizationRepository = organizationRepository;
        this.userRepository = userRepository;
    }

    public Parcel createParcel(Parcel parcel, Long organizationId, Long residentId) {

        if (organizationId == null) {
            throw new RuntimeException("Organization ID is required");
        }

        Organization organization = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new RuntimeException("Organization not found"));

        User resident = null;
        if (residentId != null) {
            resident = userRepository.findById(residentId)
                    .orElseThrow(() -> new RuntimeException("Resident not found"));

            if (!"RESIDENT".equalsIgnoreCase(resident.getRole())) {
                throw new RuntimeException("Selected user is not a resident");
            }

            if (resident.getOrganization() == null ||
                    !resident.getOrganization().getId().equals(organizationId)) {
                throw new RuntimeException("Resident does not belong to this organization");
            }
        }

        if (parcel.getTrackingNumber() == null ||
                parcel.getTrackingNumber().isBlank()) {

            String trackingNumber;

            do {
                trackingNumber = "ARR-" +
                        UUID.randomUUID().toString()
                                .substring(0, 8).toUpperCase();
            } while (parcelRepository.existsByTrackingNumber(trackingNumber));

            parcel.setTrackingNumber(trackingNumber);

        } else if (parcelRepository.existsByTrackingNumber(parcel.getTrackingNumber())) {
            throw new RuntimeException("Tracking number already exists");
        }

        parcel.setOrganization(organization);
        parcel.setResident(resident);
        if (resident != null) {
            parcel.setReceiverName(resident.getFullName());
            parcel.setReceiverPhone(resident.getPhone());
            parcel.setApartmentNumber(resident.getApartmentNumber());
            parcel.setBuildingName(resident.getBuildingName());
        }
        parcel.setStatus("RECEIVED");

        return parcelRepository.save(parcel);
    }

    public List<Parcel> getAllParcels() {
        return parcelRepository.findAll();
    }

    public Parcel getParcelById(Long id) {
        return parcelRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Parcel not found"));
    }

    public Parcel getParcelByTrackingNumber(String trackingNumber) {
        return parcelRepository.findByTrackingNumber(trackingNumber)
                .orElseThrow(() -> new RuntimeException("Parcel not found"));
    }

    public List<Parcel> getParcelsByStatus(String status) {
        return parcelRepository.findByStatus(status);
    }

    public List<Parcel> getParcelsByResident(Long residentId) {
        return parcelRepository.findByResidentId(residentId);
    }

    public List<Parcel> getParcelsByOrganization(Long organizationId) {
        return parcelRepository.findByOrganizationId(organizationId);
    }

    public Parcel updateParcelStatus(Long id, String status) {

        Parcel parcel = getParcelById(id);

        if (status == null || status.isBlank()) {
            throw new RuntimeException("Status is required");
        }

        parcel.setStatus(status.toUpperCase());

        return parcelRepository.save(parcel);
    }

    public void deleteParcel(Long id) {
        Parcel parcel = getParcelById(id);
        parcelRepository.delete(parcel);
    }
}
