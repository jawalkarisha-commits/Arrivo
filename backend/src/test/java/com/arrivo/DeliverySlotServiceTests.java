package com.arrivo;

import com.arrivo.entity.DeliverySlot;
import com.arrivo.repository.*;
import com.arrivo.service.DeliverySlotService;
import com.arrivo.service.NotificationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class DeliverySlotServiceTests {

    private DeliverySlotRepository slotRepository;
    private DeliverySlotService service;

    @BeforeEach
    void setUp() {
        slotRepository = mock(DeliverySlotRepository.class);
        service = new DeliverySlotService(
                slotRepository,
                mock(ParcelRepository.class),
                mock(UserRepository.class),
                mock(OrganizationRepository.class),
                mock(DeliverySlotAvailabilityRepository.class),
                mock(BookingAuditRepository.class),
                mock(NotificationService.class));
    }

    @Test
    void completedBookingCannotBeCancelled() {
        DeliverySlot booking = new DeliverySlot();
        booking.setId(7L);
        booking.setStatus("COMPLETED");

        when(slotRepository.findById(7L))
                .thenReturn(Optional.of(booking));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.cancelBooking(7L));

        assertEquals(409, exception.getStatusCode().value());
        verify(slotRepository, never()).save(any());
    }

    @Test
    void completedBookingCannotBeRescheduled() {
        DeliverySlot booking = new DeliverySlot();
        booking.setId(8L);
        booking.setStatus("COMPLETED");

        when(slotRepository.findById(8L))
                .thenReturn(Optional.of(booking));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.rescheduleBooking(
                        8L,
                        java.time.LocalDate.now().plusDays(1),
                        java.time.LocalTime.of(10, 0),
                        java.time.LocalTime.of(11, 0)));

        assertEquals(409, exception.getStatusCode().value());
    }
}
