
package com.arrivo.controller;

import com.arrivo.entity.DeliverySlot;
import com.arrivo.entity.DeliverySlotAvailability;
import com.arrivo.service.DeliverySlotService;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@RestController
@RequestMapping("/api/delivery-slots")
@CrossOrigin(origins = "http://localhost:5173")
public class DeliverySlotController {

    private final DeliverySlotService deliverySlotService;

    public DeliverySlotController(
            DeliverySlotService deliverySlotService) {
        this.deliverySlotService = deliverySlotService;
    }

    @PostMapping("/book")
    @PreAuthorize("hasRole('RESIDENT') or hasRole('ADMIN')")
    public DeliverySlot bookDelivery(
            @RequestParam Long parcelId,
            @RequestParam Long residentId,
            @RequestParam Long organizationId,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate deliveryDate,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.TIME)
            LocalTime startTime,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.TIME)
            LocalTime endTime,
            @RequestParam(required = false) String notes) {

        return deliverySlotService.bookDelivery(
                parcelId,
                residentId,
                organizationId,
                deliveryDate,
                startTime,
                endTime,
                notes);
    }

    @GetMapping
    public List<DeliverySlot> getAllBookings() {
        return deliverySlotService.getAllBookings();
    }

    @GetMapping("/{id}")
    public DeliverySlot getBookingById(@PathVariable Long id) {
        return deliverySlotService.getBookingById(id);
    }

    @GetMapping("/resident/{residentId}")
    public List<DeliverySlot> getBookingsByResident(
            @PathVariable Long residentId) {
        return deliverySlotService.getBookingsByResident(residentId);
    }

    @GetMapping("/organization/{organizationId}")
    public List<DeliverySlot> getBookingsByOrganization(
            @PathVariable Long organizationId) {
        return deliverySlotService.getBookingsByOrganization(
                organizationId);
    }

    @GetMapping("/parcel/{parcelId}")
    public List<DeliverySlot> getBookingsByParcel(
            @PathVariable Long parcelId) {
        return deliverySlotService.getBookingsByParcel(parcelId);
    }

    @GetMapping("/date/{date}")
    public List<DeliverySlot> getBookingsByDate(
            @PathVariable
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate date) {
        return deliverySlotService.getBookingsByDate(date);
    }

    @GetMapping("/organization/{organizationId}/date/{date}")
    public List<DeliverySlot> getBookingsByOrganizationAndDate(
            @PathVariable Long organizationId,
            @PathVariable
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate date) {
        return deliverySlotService.getBookingsByOrganizationAndDate(
                organizationId, date);
    }

    @GetMapping("/status/{status}")
    public List<DeliverySlot> getBookingsByStatus(
            @PathVariable String status) {
        return deliverySlotService.getBookingsByStatus(status);
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN') or hasRole('ORGANIZATION')")
    public DeliverySlot updateBookingStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        return deliverySlotService.updateBookingStatus(id, status);
    }

    // Complete booking and record parcel handover
    @PatchMapping("/{id}/complete")
    @PreAuthorize("hasRole('ADMIN') or hasRole('ORGANIZATION')")
    public DeliverySlot completeBooking(
            @PathVariable Long id,
            @RequestParam String deliveredTo) {
        return deliverySlotService.completeBooking(id, deliveredTo);
    }

    @PatchMapping("/{id}/reschedule")
    @PreAuthorize("hasRole('RESIDENT') or hasRole('ADMIN')")
    public DeliverySlot rescheduleBooking(
            @PathVariable Long id,
            @RequestParam(required = false) Long residentId,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate deliveryDate,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.TIME)
            LocalTime startTime,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.TIME)
            LocalTime endTime,
            @RequestParam(required = false) String notes) {

        return deliverySlotService.rescheduleBooking(
                id,
                residentId,
                deliveryDate,
                startTime,
                endTime,
                notes);
    }

    @PatchMapping("/{id}/cancel")
    @PreAuthorize("hasRole('RESIDENT') or hasRole('ADMIN') or hasRole('ORGANIZATION')")
    public DeliverySlot cancelBooking(
            @PathVariable Long id,
            @RequestParam(required = false) Long residentId,
            @RequestParam(required = false) String reason) {
        return deliverySlotService.cancelBooking(
                id, residentId, reason);
    }

    @PostMapping("/availability/organization/{organizationId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('ORGANIZATION')")
    public DeliverySlotAvailability configureAvailability(
            @PathVariable Long organizationId,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate deliveryDate,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.TIME)
            LocalTime startTime,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.TIME)
            LocalTime endTime,
            @RequestParam Integer capacity) {

        return deliverySlotService.configureAvailability(
                organizationId,
                deliveryDate,
                startTime,
                endTime,
                capacity);
    }

    @GetMapping("/availability/organization/{organizationId}")
    public List<DeliverySlotAvailability> getAvailability(
            @PathVariable Long organizationId) {
        return deliverySlotService.getAvailability(organizationId);
    }

    @GetMapping(
            "/availability/organization/{organizationId}/date/{date}")
    public List<DeliverySlotAvailability> getAvailabilityByDate(
            @PathVariable Long organizationId,
            @PathVariable
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate date) {
        return deliverySlotService.getAvailabilityByDate(
                organizationId, date);
    }

    @PatchMapping(
            "/availability/organization/{organizationId}/{availabilityId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('ORGANIZATION')")
    public DeliverySlotAvailability updateAvailability(
            @PathVariable Long organizationId,
            @PathVariable Long availabilityId,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate deliveryDate,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.TIME)
            LocalTime startTime,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.TIME)
            LocalTime endTime,
            @RequestParam Integer capacity) {
        return deliverySlotService.updateAvailability(
                organizationId,
                availabilityId,
                deliveryDate,
                startTime,
                endTime,
                capacity);
    }

    @DeleteMapping(
            "/availability/organization/{organizationId}/{availabilityId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('ORGANIZATION')")
    public void deactivateAvailability(
            @PathVariable Long organizationId,
            @PathVariable Long availabilityId) {
        deliverySlotService.deactivateAvailability(
                organizationId, availabilityId);
    }
}
