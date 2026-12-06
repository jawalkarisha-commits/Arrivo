
package com.arrivo.service;

import com.arrivo.entity.DeliverySlot;
import com.arrivo.entity.Parcel;
import com.arrivo.entity.User;
import com.arrivo.entity.Organization;
import com.arrivo.entity.DeliverySlotAvailability;
import com.arrivo.entity.BookingAudit;

import com.arrivo.repository.DeliverySlotRepository;
import com.arrivo.repository.ParcelRepository;
import com.arrivo.repository.UserRepository;
import com.arrivo.repository.OrganizationRepository;
import com.arrivo.repository.DeliverySlotAvailabilityRepository;
import com.arrivo.repository.BookingAuditRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class DeliverySlotService {

    private final DeliverySlotRepository deliverySlotRepository;
    private final ParcelRepository parcelRepository;
    private final UserRepository userRepository;
    private final OrganizationRepository organizationRepository;
    private final DeliverySlotAvailabilityRepository availabilityRepository;
    private final BookingAuditRepository bookingAuditRepository;
    private final NotificationService notificationService;

    public DeliverySlotService(
            DeliverySlotRepository deliverySlotRepository,
            ParcelRepository parcelRepository,
            UserRepository userRepository,
            OrganizationRepository organizationRepository,
            DeliverySlotAvailabilityRepository availabilityRepository,
            BookingAuditRepository bookingAuditRepository,
            NotificationService notificationService) {

        this.deliverySlotRepository = deliverySlotRepository;
        this.parcelRepository = parcelRepository;
        this.userRepository = userRepository;
        this.organizationRepository = organizationRepository;
        this.availabilityRepository = availabilityRepository;
        this.bookingAuditRepository = bookingAuditRepository;
        this.notificationService = notificationService;
    }

    @Transactional
    public DeliverySlot bookDelivery(
            Long parcelId,
            Long residentId,
            Long organizationId,
            LocalDate deliveryDate,
            LocalTime startTime,
            LocalTime endTime,
            String notes) {

        Parcel parcel = parcelRepository.findById(parcelId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND, "Parcel not found"));

        User resident = userRepository.findById(residentId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND, "Resident not found"));

        Organization organization =
                organizationRepository.findById(organizationId)
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Organization not found"));

        if (!"RESIDENT".equalsIgnoreCase(resident.getRole())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only residents can book delivery");
        }

        if (parcel.getResident() == null
                || !parcel.getResident().getId().equals(residentId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "This parcel does not belong to this resident");
        }

        if (parcel.getOrganization() == null
                || !parcel.getOrganization().getId().equals(organizationId)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Parcel does not belong to this organization");
        }

        boolean parcelAlreadyBooked = deliverySlotRepository
                .findByParcelId(parcelId).stream()
                .anyMatch(existingBooking ->
                        !"CANCELLED".equalsIgnoreCase(
                                existingBooking.getStatus()));

        if (parcelAlreadyBooked) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This parcel already has an active booking");
        }

        if (!"RECEIVED".equalsIgnoreCase(parcel.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only received parcels can be scheduled");
        }

        validateAvailableWindow(
                organizationId, deliveryDate, startTime, endTime);

        boolean residentHasOverlap = deliverySlotRepository
                .findActiveOverlaps(
                        organizationId, deliveryDate, startTime, endTime)
                .stream()
                .anyMatch(booking ->
                        booking.getResident() != null
                        && residentId.equals(booking.getResident().getId()));

        if (residentHasOverlap) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "The resident already has an overlapping booking");
        }

        DeliverySlot booking = new DeliverySlot();

        booking.setParcel(parcel);
        booking.setResident(resident);
        booking.setOrganization(organization);
        booking.setDeliveryDate(deliveryDate);
        booking.setStartTime(startTime);
        booking.setEndTime(endTime);
        booking.setStatus("BOOKED");
        booking.setNotes(notes);

        parcel.setStatus("SCHEDULED");
        parcelRepository.save(parcel);

        return deliverySlotRepository.save(booking);
    }

    public List<DeliverySlot> getAllBookings() {
        return deliverySlotRepository.findAll();
    }

    public DeliverySlot getBookingById(Long id) {
        return deliverySlotRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND, "Booking not found"));
    }

    public List<DeliverySlot> getBookingsByResident(Long residentId) {
        return deliverySlotRepository.findByResidentId(residentId);
    }

    public List<DeliverySlot> getBookingsByOrganization(
            Long organizationId) {
        return deliverySlotRepository.findByOrganizationId(organizationId);
    }

    public List<DeliverySlot> getBookingsByParcel(Long parcelId) {
        return deliverySlotRepository.findByParcelId(parcelId);
    }

    public List<DeliverySlot> getBookingsByDate(LocalDate date) {
        return deliverySlotRepository.findByDeliveryDate(date);
    }

    public List<DeliverySlot> getBookingsByOrganizationAndDate(
            Long organizationId,
            LocalDate date) {
        return deliverySlotRepository
                .findByOrganizationIdAndDeliveryDate(organizationId, date);
    }

    public List<DeliverySlot> getBookingsByStatus(String status) {
        if (status == null || status.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Booking status is required");
        }

        return deliverySlotRepository.findByStatus(status.toUpperCase());
    }

    @Transactional
    public DeliverySlot updateBookingStatus(Long id, String status) {

        if (status == null || status.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Booking status is required");
        }

        String normalizedStatus = status.trim().toUpperCase();

        if (!List.of("BOOKED", "CANCELLED", "COMPLETED")
                .contains(normalizedStatus)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid booking status");
        }

        if ("COMPLETED".equals(normalizedStatus)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Use the complete endpoint and provide the collector name");
        }

        if ("CANCELLED".equals(normalizedStatus)) {
            return cancelBooking(id);
        }

        DeliverySlot booking = getBookingById(id);

        if (!"BOOKED".equalsIgnoreCase(booking.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only active bookings can remain BOOKED");
        }

        return booking;
    }

    @Transactional
    public DeliverySlot completeBooking(Long id, String deliveredTo) {

        DeliverySlot booking = getBookingById(id);

        if (!"BOOKED".equalsIgnoreCase(booking.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only active bookings can be completed");
        }

        if (deliveredTo == null || deliveredTo.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Collector name is required");
        }

        Parcel parcel = booking.getParcel();

        if (parcel == null
                || !"SCHEDULED".equalsIgnoreCase(parcel.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Parcel is not scheduled for handover");
        }

        booking.setStatus("COMPLETED");

        parcel.setStatus("DELIVERED");
        parcel.setDeliveredTo(deliveredTo.trim());
        parcel.setDeliveredAt(LocalDateTime.now());

        parcelRepository.save(parcel);

        DeliverySlot saved = deliverySlotRepository.save(booking);

        BookingAudit audit = new BookingAudit();
        audit.setBooking(saved);
        audit.setAction("COMPLETED");
        audit.setReason(deliveredTo.trim());
        bookingAuditRepository.save(audit);

        if (saved.getResident() != null) {
            notificationService.create(
                    saved.getResident().getId(),
                    "DELIVERY_COMPLETED",
                    "Parcel delivery has been completed.");
        }

        return saved;
    }

    @Transactional
    public DeliverySlot rescheduleBooking(
            Long id,
            LocalDate deliveryDate,
            LocalTime startTime,
            LocalTime endTime) {
        return rescheduleBooking(
                id, null, deliveryDate, startTime, endTime, null);
    }

    @Transactional
    public DeliverySlot rescheduleBooking(
            Long id,
            Long residentId,
            LocalDate deliveryDate,
            LocalTime startTime,
            LocalTime endTime,
            String notes) {

        DeliverySlot booking = getBookingById(id);

        if ("COMPLETED".equalsIgnoreCase(booking.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A completed booking cannot be rescheduled");
        }

        if ("CANCELLED".equalsIgnoreCase(booking.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A cancelled booking cannot be rescheduled");
        }

        if (residentId != null
                && (booking.getResident() == null
                || !residentId.equals(booking.getResident().getId()))) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "This booking does not belong to the resident");
        }

        validateDeliveryWindow(deliveryDate, startTime, endTime);

        validateAvailableWindow(
                booking.getOrganization().getId(),
                deliveryDate,
                startTime,
                endTime,
                booking.getId());

        boolean residentHasOverlap = deliverySlotRepository
                .findActiveOverlaps(
                        booking.getOrganization().getId(),
                        deliveryDate,
                        startTime,
                        endTime)
                .stream()
                .anyMatch(existing ->
                        existing.getId() != null
                        && !existing.getId().equals(booking.getId())
                        && existing.getResident() != null
                        && booking.getResident() != null
                        && existing.getResident().getId()
                        .equals(booking.getResident().getId()));

        if (residentHasOverlap) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "The resident already has an overlapping booking");
        }

        LocalDate previousDate = booking.getDeliveryDate();
        LocalTime previousStartTime = booking.getStartTime();
        LocalTime previousEndTime = booking.getEndTime();

        booking.setDeliveryDate(deliveryDate);
        booking.setStartTime(startTime);
        booking.setEndTime(endTime);

        if (notes != null) {
            booking.setNotes(notes);
        }

        DeliverySlot saved = deliverySlotRepository.save(booking);

        BookingAudit audit = new BookingAudit();
        audit.setBooking(saved);
        audit.setAction("RESCHEDULED");
        audit.setPreviousDate(previousDate);
        audit.setPreviousStartTime(previousStartTime);
        audit.setPreviousEndTime(previousEndTime);
        audit.setNewDate(deliveryDate);
        audit.setNewStartTime(startTime);
        audit.setNewEndTime(endTime);
        bookingAuditRepository.save(audit);

        if (saved.getResident() != null) {
            notificationService.create(
                    saved.getResident().getId(),
                    "BOOKING_RESCHEDULED",
                    "Your parcel delivery booking was rescheduled.");
        }

        return saved;
    }

    @Transactional
    public DeliverySlot cancelBooking(Long id) {
        return cancelBooking(id, null);
    }

    @Transactional
    public DeliverySlot cancelBooking(Long id, Long residentId) {
        return cancelBooking(id, residentId, null);
    }

    @Transactional
    public DeliverySlot cancelBooking(
            Long id,
            Long residentId,
            String reason) {
        DeliverySlot booking = getBookingById(id);

        if ("COMPLETED".equalsIgnoreCase(booking.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A completed booking cannot be cancelled");
        }

        if ("CANCELLED".equalsIgnoreCase(booking.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This booking is already cancelled");
        }

        if (residentId != null
                && (booking.getResident() == null
                || !residentId.equals(booking.getResident().getId()))) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "This booking does not belong to the resident");
        }

        booking.setStatus("CANCELLED");

        Parcel parcel = booking.getParcel();

        if (parcel != null) {
            parcel.setStatus("RECEIVED");
            parcelRepository.save(parcel);
        }

        DeliverySlot saved = deliverySlotRepository.save(booking);

        BookingAudit audit = new BookingAudit();
        audit.setBooking(saved);
        audit.setAction("CANCELLED");
        audit.setReason(reason == null || reason.isBlank()
                ? "Cancelled by resident"
                : reason.trim());
        bookingAuditRepository.save(audit);

        if (saved.getResident() != null) {
            notificationService.create(
                    saved.getResident().getId(),
                    "BOOKING_CANCELLED",
                    "Your parcel delivery booking was cancelled.");
        }

        return saved;
    }

    @Transactional
    public DeliverySlotAvailability configureAvailability(
            Long organizationId,
            LocalDate deliveryDate,
            LocalTime startTime,
            LocalTime endTime,
            Integer capacity) {

        Organization organization = organizationRepository.findById(organizationId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Organization not found"));

        validateDeliveryWindow(deliveryDate, startTime, endTime);

        if (capacity == null || capacity < 1) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Capacity must be at least 1");
        }

        List<DeliverySlotAvailability> existingWindows =
                availabilityRepository
                        .findByOrganizationIdAndDeliveryDateAndActive(
                                organizationId, deliveryDate, true);

        boolean overlaps = existingWindows.stream().anyMatch(window ->
                startTime.isBefore(window.getEndTime())
                && endTime.isAfter(window.getStartTime()));

        if (overlaps) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "An availability window already overlaps this date and time");
        }

        boolean exactExists = availabilityRepository
                .findByOrganizationIdAndDeliveryDateAndStartTimeAndEndTimeAndActive(
                        organizationId,
                        deliveryDate,
                        startTime,
                        endTime,
                        true)
                .isPresent();

        if (exactExists) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This availability window already exists");
        }

        DeliverySlotAvailability availability =
                new DeliverySlotAvailability();

        availability.setOrganization(organization);
        availability.setDeliveryDate(deliveryDate);
        availability.setStartTime(startTime);
        availability.setEndTime(endTime);
        availability.setCapacity(capacity);
        availability.setActive(true);

        return availabilityRepository.save(availability);
    }

    public List<DeliverySlotAvailability> getAvailability(
            Long organizationId) {

        organizationRepository.findById(organizationId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Organization not found"));

        return availabilityRepository
                .findByOrganizationIdAndActive(organizationId, true);
    }

    public List<DeliverySlotAvailability> getAvailabilityByDate(
            Long organizationId,
            LocalDate deliveryDate) {

        organizationRepository.findById(organizationId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Organization not found"));

        return availabilityRepository
                .findByOrganizationIdAndDeliveryDateAndActive(
                        organizationId, deliveryDate, true);
    }

    @Transactional
    public DeliverySlotAvailability updateAvailability(
            Long organizationId,
            Long availabilityId,
            LocalDate deliveryDate,
            LocalTime startTime,
            LocalTime endTime,
            Integer capacity) {
        DeliverySlotAvailability availability =
                availabilityRepository.findById(availabilityId)
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Availability window not found"));

        if (!organizationId.equals(
                availability.getOrganization().getId())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Availability window does not belong to this organization");
        }

        validateDeliveryWindow(deliveryDate, startTime, endTime);

        if (capacity == null || capacity < 1) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Capacity must be at least 1");
        }

        boolean overlap = availabilityRepository
                .findByOrganizationIdAndDeliveryDateAndActive(
                        organizationId, deliveryDate, true)
                .stream()
                .anyMatch(window ->
                        !window.getId().equals(availabilityId)
                        && startTime.isBefore(window.getEndTime())
                        && endTime.isAfter(window.getStartTime()));

        if (overlap) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "An availability window already overlaps this date and time");
        }

        availability.setDeliveryDate(deliveryDate);
        availability.setStartTime(startTime);
        availability.setEndTime(endTime);
        availability.setCapacity(capacity);

        return availabilityRepository.save(availability);
    }

    @Transactional
    public void deactivateAvailability(
            Long organizationId,
            Long availabilityId) {

        DeliverySlotAvailability availability =
                availabilityRepository.findById(availabilityId)
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Availability window not found"));

        if (!organizationId.equals(
                availability.getOrganization().getId())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Availability window does not belong to this organization");
        }

        availability.setActive(false);
        availabilityRepository.save(availability);
    }

    private void validateAvailableWindow(
            Long organizationId,
            LocalDate deliveryDate,
            LocalTime startTime,
            LocalTime endTime) {

        validateAvailableWindow(
                organizationId,
                deliveryDate,
                startTime,
                endTime,
                null);
    }

    private void validateAvailableWindow(
            Long organizationId,
            LocalDate deliveryDate,
            LocalTime startTime,
            LocalTime endTime,
            Long excludedBookingId) {

        validateDeliveryWindow(deliveryDate, startTime, endTime);

        DeliverySlotAvailability availability =
                availabilityRepository
                        .findContainingAvailability(
                                organizationId,
                                deliveryDate,
                                startTime,
                                endTime)
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.BAD_REQUEST,
                                        "This date and time window is not available"));

        long bookedCount = deliverySlotRepository
                .findActiveOverlaps(
                        organizationId,
                        deliveryDate,
                        startTime,
                        endTime)
                .stream()
                .filter(booking ->
                        excludedBookingId == null
                        || !excludedBookingId.equals(booking.getId()))
                .count();

        if (bookedCount >= availability.getCapacity()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This delivery slot is full");
        }
    }

    private void validateDeliveryWindow(
            LocalDate deliveryDate,
            LocalTime startTime,
            LocalTime endTime) {

        if (deliveryDate == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Delivery date is required");
        }

        if (deliveryDate.isBefore(LocalDate.now())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "The new delivery date cannot be in the past");
        }

        if (startTime == null || endTime == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Start time and end time are required");
        }

        if (!endTime.isAfter(startTime)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "End time must be after start time");
        }

        if (deliveryDate.equals(LocalDate.now())
                && startTime.isBefore(LocalTime.now())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "The new delivery time cannot be in the past");
        }
    }
}
