
package com.arrivo.repository;

import com.arrivo.entity.DeliverySlotAvailability;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public interface DeliverySlotAvailabilityRepository
        extends JpaRepository<DeliverySlotAvailability, Long> {

    List<DeliverySlotAvailability> findByOrganizationIdAndDeliveryDateAndActive(
            Long organizationId,
            LocalDate deliveryDate,
            Boolean active);

    List<DeliverySlotAvailability> findByOrganizationIdAndActive(
            Long organizationId,
            Boolean active);

    // Existing method: used when creating availability windows
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<DeliverySlotAvailability>
    findByOrganizationIdAndDeliveryDateAndStartTimeAndEndTimeAndActive(
            Long organizationId,
            LocalDate deliveryDate,
            LocalTime startTime,
            LocalTime endTime,
            Boolean active);

    // New method: allows bookings inside an availability window
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT a FROM DeliverySlotAvailability a
        WHERE a.organization.id = :organizationId
        AND a.deliveryDate = :deliveryDate
        AND a.startTime <= :startTime
        AND a.endTime >= :endTime
        AND a.active = true
    """)
    Optional<DeliverySlotAvailability> findContainingAvailability(
            @Param("organizationId") Long organizationId,
            @Param("deliveryDate") LocalDate deliveryDate,
            @Param("startTime") LocalTime startTime,
            @Param("endTime") LocalTime endTime);
}
