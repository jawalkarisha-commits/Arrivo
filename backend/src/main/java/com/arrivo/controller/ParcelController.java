
package com.arrivo.controller;

import com.arrivo.entity.Parcel;
import com.arrivo.service.ParcelService;

import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;

@RestController
@RequestMapping("/api/parcels")
@CrossOrigin(origins = "http://localhost:5173")
public class ParcelController {

    private final ParcelService parcelService;

    public ParcelController(ParcelService parcelService) {
        this.parcelService = parcelService;
    }

    // Register an incoming parcel
    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('ORGANIZATION')")
    public Parcel createParcel(
            @RequestBody Parcel parcel,
            @RequestParam Long organizationId,
            @RequestParam(required = false) Long residentId) {

        return parcelService.createParcel(parcel, organizationId, residentId);
    }

    // Get all parcels
    @GetMapping
    public List<Parcel> getAllParcels() {
        return parcelService.getAllParcels();
    }

    // Get parcel by ID
    @GetMapping("/{id}")
    public Parcel getParcelById(@PathVariable Long id) {
        return parcelService.getParcelById(id);
    }

    // Track parcel
    @GetMapping("/track/{trackingNumber}")
    public Parcel trackParcel(@PathVariable String trackingNumber) {
        return parcelService.getParcelByTrackingNumber(trackingNumber);
    }

    // Filter parcels by status
    @GetMapping("/status/{status}")
    public List<Parcel> getParcelsByStatus(@PathVariable String status) {
        return parcelService.getParcelsByStatus(status);
    }

    // Get parcels for a resident
    @GetMapping("/resident/{residentId}")
    public List<Parcel> getParcelsByResident(@PathVariable Long residentId) {
        return parcelService.getParcelsByResident(residentId);
    }

    // Get parcels for an organization
    @GetMapping("/organization/{organizationId}")
    public List<Parcel> getParcelsByOrganization(
            @PathVariable Long organizationId) {

        return parcelService.getParcelsByOrganization(organizationId);
    }

    // Update parcel status
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN') or hasRole('ORGANIZATION')")
    public Parcel updateParcelStatus(
            @PathVariable Long id,
            @RequestParam String status) {

        return parcelService.updateParcelStatus(id, status);
    }

    // Delete parcel
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('ORGANIZATION')")
    public String deleteParcel(@PathVariable Long id) {
        parcelService.deleteParcel(id);
        return "Parcel deleted successfully";
    }
}
