package com.arrivo.controller;

import com.arrivo.entity.Notification;
import com.arrivo.service.NotificationService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
@CrossOrigin(origins = "http://localhost:5173")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(
            NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping("/user/{userId}")
    @PreAuthorize("isAuthenticated()")
    public List<Notification> getNotifications(
            @PathVariable Long userId) {
        return notificationService.getByUser(userId);
    }

    @GetMapping("/user/{userId}/unread-count")
    @PreAuthorize("isAuthenticated()")
    public Map<String, Long> getUnreadCount(
            @PathVariable Long userId) {
        return Map.of(
                "unreadCount",
                notificationService.getUnreadCount(userId));
    }

    @PatchMapping("/{notificationId}/read")
    @PreAuthorize("isAuthenticated()")
    public Notification markAsRead(
            @PathVariable Long notificationId) {
        return notificationService.markAsRead(notificationId);
    }
}
