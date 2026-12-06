package com.arrivo.entity;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "booking_audits")
public class BookingAudit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "booking_id", nullable = false)
    private DeliverySlot booking;

    @Column(nullable = false)
    private String action;

    private String reason;
    private Long performedByUserId;
    private LocalDate previousDate;
    private LocalTime previousStartTime;
    private LocalTime previousEndTime;
    private LocalDate newDate;
    private LocalTime newStartTime;
    private LocalTime newEndTime;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public DeliverySlot getBooking() { return booking; }
    public void setBooking(DeliverySlot booking) { this.booking = booking; }
    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public Long getPerformedByUserId() { return performedByUserId; }
    public void setPerformedByUserId(Long performedByUserId) { this.performedByUserId = performedByUserId; }
    public LocalDate getPreviousDate() { return previousDate; }
    public void setPreviousDate(LocalDate previousDate) { this.previousDate = previousDate; }
    public LocalTime getPreviousStartTime() { return previousStartTime; }
    public void setPreviousStartTime(LocalTime previousStartTime) { this.previousStartTime = previousStartTime; }
    public LocalTime getPreviousEndTime() { return previousEndTime; }
    public void setPreviousEndTime(LocalTime previousEndTime) { this.previousEndTime = previousEndTime; }
    public LocalDate getNewDate() { return newDate; }
    public void setNewDate(LocalDate newDate) { this.newDate = newDate; }
    public LocalTime getNewStartTime() { return newStartTime; }
    public void setNewStartTime(LocalTime newStartTime) { this.newStartTime = newStartTime; }
    public LocalTime getNewEndTime() { return newEndTime; }
    public void setNewEndTime(LocalTime newEndTime) { this.newEndTime = newEndTime; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
