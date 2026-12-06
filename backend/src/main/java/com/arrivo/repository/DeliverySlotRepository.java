
package com.arrivo.repository;

import com.arrivo.entity.DeliverySlot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public interface DeliverySlotRepository
        extends JpaRepository<DeliverySlot, Long> {

    List<DeliverySlot> findByResidentId(Long residentId);

    List<DeliverySlot> findByOrganizationId(Long organizationId);

    List<DeliverySlot> findByParcelId(Long parcelId);

    List<DeliverySlot> findByStatus(String status);

    List<DeliverySlot> findByDeliveryDate(LocalDate deliveryDate);

    List<DeliverySlot> findByOrganizationIdAndDeliveryDate(
            Long organizationId,
            LocalDate deliveryDate
    );

    List<DeliverySlot> findByResidentIdAndStatus(
            Long residentId,
            String status
    );

    @Query("""
            select count(d) from DeliverySlot d
            where d.organization.id = :organizationId
              and d.deliveryDate = :deliveryDate
              and d.status <> 'CANCELLED'
              and d.startTime < :endTime
              and d.endTime > :startTime
            """)
    long countActiveBookingsInWindow(
            @Param("organizationId") Long organizationId,
            @Param("deliveryDate") LocalDate deliveryDate,
            @Param("startTime") LocalTime startTime,
            @Param("endTime") LocalTime endTime);

    @Query("""
            select d from DeliverySlot d
            where d.organization.id = :organizationId
              and d.deliveryDate = :deliveryDate
              and d.status <> 'CANCELLED'
              and d.startTime < :endTime
              and d.endTime > :startTime
            """)
    List<DeliverySlot> findActiveOverlaps(
            @Param("organizationId") Long organizationId,
            @Param("deliveryDate") LocalDate deliveryDate,
            @Param("startTime") LocalTime startTime,
            @Param("endTime") LocalTime endTime);

    Optional<DeliverySlot> findFirstByParcelIdAndStatusNot(
            Long parcelId,
            String status);

    long countByResidentIdAndStatus(Long residentId, String status);

    long countByOrganizationIdAndStatus(Long organizationId, String status);
}
