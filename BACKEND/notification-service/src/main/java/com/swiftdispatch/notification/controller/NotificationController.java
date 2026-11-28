package com.swiftdispatch.notification.controller;

import com.swiftdispatch.notification.dto.CreateNotificationRequest;
import com.swiftdispatch.notification.dto.NotificationResponse;
import com.swiftdispatch.notification.service.NotificationService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    /**
     * Create new notification (inter-service or direct).
     * POST /api/notifications
     */
    @PostMapping
    public ResponseEntity<?> createNotification(@Valid @RequestBody CreateNotificationRequest request) {
        try {
            NotificationResponse res = notificationService.createNotification(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(res);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("success", false, "error", e.getMessage()));
        }
    }

    /**
     * Retrieve notifications.
     * GET /api/notifications?targetRole=...&userId=...&unreadOnly=...
     */
    @GetMapping
    public ResponseEntity<List<NotificationResponse>> getNotifications(
            @RequestParam(name = "targetRole", required = false) String targetRole,
            @RequestParam(name = "userId", required = false) String userId,
            @RequestParam(name = "unreadOnly", required = false) Boolean unreadOnly) {
        return ResponseEntity.ok(notificationService.getNotifications(targetRole, userId, unreadOnly));
    }

    /**
     * Get single notification by ID.
     * GET /api/notifications/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getNotificationById(@PathVariable("id") String id) {
        try {
            return ResponseEntity.ok(notificationService.getNotificationById(id));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("success", false, "error", e.getMessage()));
        }
    }

    /**
     * Mark single notification as read.
     * PUT /api/notifications/{id}/read
     */
    @PutMapping("/{id}/read")
    public ResponseEntity<?> markAsRead(@PathVariable("id") String id) {
        try {
            return ResponseEntity.ok(notificationService.markAsRead(id));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("success", false, "error", e.getMessage()));
        }
    }

    /**
     * Mark single notification as read (PATCH alias).
     * PATCH /api/notifications/{id}/read
     */
    @PatchMapping("/{id}/read")
    public ResponseEntity<?> patchMarkAsRead(@PathVariable("id") String id) {
        return markAsRead(id);
    }

    /**
     * Mark all notifications as read.
     * PUT /api/notifications/read-all
     * PUT /api/notifications/mark-all-read
     * POST /api/notifications/read-all
     * POST /api/notifications/mark-all-read
     */
    @PutMapping("/read-all")
    public ResponseEntity<?> markAllAsRead(
            @RequestParam(name = "userId", required = false) String userId,
            @RequestParam(name = "targetRole", required = false) String targetRole) {
        notificationService.markAllAsRead(userId, targetRole);
        return ResponseEntity.ok(Map.of("success", true, "message", "All notifications marked as read"));
    }

    @PutMapping("/mark-all-read")
    public ResponseEntity<?> markAllAsReadPut(
            @RequestParam(name = "userId", required = false) String userId,
            @RequestParam(name = "targetRole", required = false) String targetRole) {
        return markAllAsRead(userId, targetRole);
    }

    @PostMapping("/read-all")
    public ResponseEntity<?> markAllAsReadPost(
            @RequestParam(name = "userId", required = false) String userId,
            @RequestParam(name = "targetRole", required = false) String targetRole) {
        return markAllAsRead(userId, targetRole);
    }

    @PostMapping("/mark-all-read")
    public ResponseEntity<?> markAllAsReadPostAlt(
            @RequestParam(name = "userId", required = false) String userId,
            @RequestParam(name = "targetRole", required = false) String targetRole) {
        return markAllAsRead(userId, targetRole);
    }

    /**
     * Delete notification.
     * DELETE /api/notifications/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteNotification(@PathVariable("id") String id) {
        try {
            notificationService.deleteNotification(id);
            return ResponseEntity.ok(Map.of("success", true, "message", "Notification deleted", "id", id));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("success", false, "error", e.getMessage()));
        }
    }

    /**
     * Count unread notifications.
     * GET /api/notifications/unread-count?userId=...&targetRole=...
     * GET /api/notifications/unread/count?userId=...&targetRole=...
     */
    @GetMapping("/unread-count")
    public ResponseEntity<Map<String, Long>> getUnreadCount(
            @RequestParam(name = "userId", required = false) String userId,
            @RequestParam(name = "targetRole", required = false) String targetRole) {
        long count = notificationService.getUnreadCount(userId, targetRole);
        return ResponseEntity.ok(Map.of("unreadCount", count));
    }

    @GetMapping("/unread/count")
    public ResponseEntity<Map<String, Long>> getUnreadCountAlt(
            @RequestParam(name = "userId", required = false) String userId,
            @RequestParam(name = "targetRole", required = false) String targetRole) {
        return getUnreadCount(userId, targetRole);
    }

    /**
     * Health check endpoint.
     * GET /api/notifications/health
     */
    @GetMapping("/health")
    public ResponseEntity<?> health() {
        return ResponseEntity.ok(Map.of("status", "UP", "service", "SwiftDispatch Notification Service"));
    }
}
