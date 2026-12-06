package com.arrivo.repository;

import com.arrivo.entity.BookingAudit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookingAuditRepository
        extends JpaRepository<BookingAudit, Long> {
    List<BookingAudit> findByBookingIdOrderByCreatedAtDesc(Long bookingId);
}
