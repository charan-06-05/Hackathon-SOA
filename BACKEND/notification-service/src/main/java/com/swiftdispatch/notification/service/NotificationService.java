package com.swiftdispatch.notification.service;

import com.swiftdispatch.notification.dto.CreateNotificationRequest;
import com.swiftdispatch.notification.dto.NotificationResponse;
import com.swiftdispatch.notification.model.Notification;
import com.swiftdispatch.notification.repository.NotificationRepository;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    @Autowired
    private NotificationRepository notificationRepository;

    @PostConstruct
    public void seedInitialDemoNotifications() {
        if (notificationRepository.count() == 0) {
            log.info("Seeding initial SwiftDispatch demo notifications in PostgreSQL...");

            seedNotification("notif-1", "Out for Delivery: SWD-8942-IN",
                    "Your shipment SWD-8942-IN is out for delivery with courier Suresh Kumar.",
                    "status_update", "customer", "SWD-8942-IN", "CUST-1001", false, "10 minutes ago");

            seedNotification("notif-2", "New Shipment Unassigned",
                    "Shipment SWD-3180-IN booked from Ahmedabad requires courier assignment.",
                    "assignment", "admin", "SWD-3180-IN", null, false, "35 minutes ago");

            seedNotification("notif-3", "New Delivery Assignment",
                    "You have been assigned to pick up shipment SWD-7705-IN at Jubilee Hills.",
                    "assignment", "courier", "SWD-7705-IN", "CR-201", false, "1 hour ago");

            seedNotification("notif-4", "Payment Confirmed",
                    "Invoice INV-2024-001 has been settled successfully for shipment SWD-8942-IN.",
                    "booking", "customer", "SWD-8942-IN", "CUST-1001", true, "Yesterday");

            seedNotification("notif-5", "⚠️ Delivery Delay Alert: SWD-3180-IN",
                    "Shipment SWD-3180-IN has encountered transit congestion. Smart ETA recalculated: Nov 30, 08:30 PM (+3 hrs delay).",
                    "delay_alert", "customer", "SWD-3180-IN", "CUST-1001", false, "15 minutes ago");

            log.info("Demo notifications seeded successfully.");
        }
    }

    private void seedNotification(String id, String title, String msg, String type, String targetRole, String trackingId, String userId, boolean read, String time) {
        Notification n = new Notification();
        n.setId(id);
        n.setTitle(title);
        n.setMessage(msg);
        n.setType(type);
        n.setTargetRole(targetRole);
        n.setRelatedTrackingId(trackingId);
        n.setUserId(userId);
        n.setRead(read);
        n.setTimestamp(time);
        notificationRepository.save(n);
    }

    /**
     * Create new notification
     */
    @Transactional
    public NotificationResponse createNotification(CreateNotificationRequest req) {
        Notification n = new Notification();
        n.setId("notif-" + UUID.randomUUID().toString().substring(0, 8));
        n.setTitle(req.getTitle());
        n.setMessage(req.getMessage());
        n.setType(req.getType() != null ? req.getType() : "status_update");
        n.setTargetRole(req.getTargetRole() != null ? req.getTargetRole() : "all");
        n.setRelatedTrackingId(req.getRelatedTrackingId());
        n.setUserId(req.getUserId());
        n.setRead(false);
        n.setTimestamp(LocalDateTime.now().format(DateTimeFormatter.ofPattern("MMM dd, hh:mm a")));

        Notification saved = notificationRepository.save(n);
        log.info("Notification created: id={}, title={}, targetRole={}", saved.getId(), saved.getTitle(), saved.getTargetRole());

        return NotificationResponse.fromEntity(saved);
    }

    /**
     * Retrieve notifications with filters
     */
    public List<NotificationResponse> getNotifications(String targetRole, String userId, Boolean unreadOnly) {
        List<Notification> list;

        if (userId != null && !userId.isBlank()) {
            list = notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);
        } else if (targetRole != null && !targetRole.isBlank()) {
            if (Boolean.TRUE.equals(unreadOnly)) {
                list = notificationRepository.findByTargetRoleIgnoreCaseAndReadFalseOrderByCreatedAtDesc(targetRole);
            } else {
                list = notificationRepository.findByTargetRoleIgnoreCaseOrTargetRoleIgnoreCaseOrderByCreatedAtDesc(targetRole, "all");
            }
        } else {
            list = notificationRepository.findAllByOrderByCreatedAtDesc();
        }

        return list.stream()
                .map(NotificationResponse::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Get single notification by ID
     */
    public NotificationResponse getNotificationById(String id) {
        Notification n = notificationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Notification not found: " + id));
        return NotificationResponse.fromEntity(n);
    }

    /**
     * Mark single notification as read
     */
    @Transactional
    public NotificationResponse markAsRead(String id) {
        Notification n = notificationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Notification not found: " + id));

        n.setRead(true);
        Notification updated = notificationRepository.save(n);
        return NotificationResponse.fromEntity(updated);
    }

    /**
     * Mark all notifications as read for a user / role
     */
    @Transactional
    public void markAllAsRead(String userId, String targetRole) {
        notificationRepository.markAllAsReadForUserOrRole(userId, targetRole);
    }

    /**
     * Delete notification
     */
    @Transactional
    public void deleteNotification(String id) {
        if (!notificationRepository.existsById(id)) {
            throw new IllegalArgumentException("Notification not found: " + id);
        }
        notificationRepository.deleteById(id);
    }

    /**
     * Unread count
     */
    public long getUnreadCount(String userId, String targetRole) {
        if (userId != null && !userId.isBlank()) {
            return notificationRepository.countByUserIdAndReadFalse(userId);
        } else if (targetRole != null && !targetRole.isBlank()) {
            return notificationRepository.countByTargetRoleIgnoreCaseAndReadFalse(targetRole);
        }
        return 0;
    }
}
