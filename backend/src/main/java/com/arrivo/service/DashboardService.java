package com.arrivo.service;

import com.arrivo.repository.DeliverySlotRepository;
import com.arrivo.repository.ParcelRepository;
import com.arrivo.repository.UserRepository;
import com.arrivo.repository.OrganizationRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class DashboardService {

    private final ParcelRepository parcelRepository;
    private final DeliverySlotRepository deliverySlotRepository;
    private final UserRepository userRepository;
    private final OrganizationRepository organizationRepository;

    public DashboardService(
            ParcelRepository parcelRepository,
            DeliverySlotRepository deliverySlotRepository,
            UserRepository userRepository,
            OrganizationRepository organizationRepository) {
        this.parcelRepository = parcelRepository;
        this.deliverySlotRepository = deliverySlotRepository;
        this.userRepository = userRepository;
        this.organizationRepository = organizationRepository;
    }

    public Map<String, Object> residentDashboard(Long residentId) {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();
        boolean admin = authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));
        if (!admin
                && !residentId.toString()
                .equals(authentication.getName())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot access another resident's dashboard");
        }

        userRepository.findById(residentId)
                .orElseThrow(() ->
                        new RuntimeException("Resident not found"));

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("receivedParcels",
                parcelRepository.findByResidentIdAndStatus(
                        residentId, "RECEIVED").size());
        result.put("scheduledParcels",
                parcelRepository.findByResidentIdAndStatus(
                        residentId, "SCHEDULED").size());
        result.put("deliveredParcels",
                parcelRepository.findByResidentIdAndStatus(
                        residentId, "DELIVERED").size());
        result.put("activeBookings",
                deliverySlotRepository.countByResidentIdAndStatus(
                        residentId, "BOOKED"));
        result.put("completedBookings",
                deliverySlotRepository.countByResidentIdAndStatus(
                        residentId, "COMPLETED"));
        result.put("cancelledBookings",
                deliverySlotRepository.countByResidentIdAndStatus(
                        residentId, "CANCELLED"));
        return result;
    }

    public Map<String, Object> organizationDashboard(
            Long organizationId) {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();
        boolean admin = authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));
        if (!admin
                && !(authentication.getDetails() instanceof Map<?, ?> details
                && organizationId.toString()
                .equals(String.valueOf(details.get("organizationId"))))) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot access another organization's dashboard");
        }

        organizationRepository.findById(organizationId)
                .orElseThrow(() ->
                        new RuntimeException("Organization not found"));

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("receivedParcels",
                parcelRepository.findByStatus("RECEIVED").stream()
                        .filter(parcel -> parcel.getOrganization() != null
                                && organizationId.equals(
                                parcel.getOrganization().getId()))
                        .count());
        result.put("scheduledParcels",
                parcelRepository.findByStatus("SCHEDULED").stream()
                        .filter(parcel -> parcel.getOrganization() != null
                                && organizationId.equals(
                                parcel.getOrganization().getId()))
                        .count());
        result.put("deliveredParcels",
                parcelRepository.findByStatus("DELIVERED").stream()
                        .filter(parcel -> parcel.getOrganization() != null
                                && organizationId.equals(
                                parcel.getOrganization().getId()))
                        .count());
        result.put("activeBookings",
                deliverySlotRepository.countByOrganizationIdAndStatus(
                        organizationId, "BOOKED"));
        result.put("completedBookings",
                deliverySlotRepository.countByOrganizationIdAndStatus(
                        organizationId, "COMPLETED"));
        result.put("cancelledBookings",
                deliverySlotRepository.countByOrganizationIdAndStatus(
                        organizationId, "CANCELLED"));
        result.put("residentCount",
                userRepository.findByOrganizationId(
                        organizationId).stream()
                        .filter(user -> "RESIDENT"
                                .equalsIgnoreCase(user.getRole()))
                        .count());
        return result;
    }
}
