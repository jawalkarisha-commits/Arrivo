package com.arrivo.controller;

import com.arrivo.entity.BookingAudit;
import com.arrivo.repository.BookingAuditRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/booking-audits")
@CrossOrigin(origins = "http://localhost:5173")
public class BookingAuditController {

    private final BookingAuditRepository bookingAuditRepository;

    public BookingAuditController(
            BookingAuditRepository bookingAuditRepository) {
        this.bookingAuditRepository = bookingAuditRepository;
    }

    @GetMapping("/booking/{bookingId}")
    @PreAuthorize("isAuthenticated()")
    public List<BookingAudit> getBookingHistory(
            @PathVariable Long bookingId) {
        return bookingAuditRepository
                .findByBookingIdOrderByCreatedAtDesc(bookingId);
    }
}
