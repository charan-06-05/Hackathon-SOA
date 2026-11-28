package com.swiftdispatch.notification.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "notifications", indexes = {
    @Index(name = "idx_notif_user_id", columnList = "userId"),
    @Index(name = "idx_notif_target_role", columnList = "targetRole"),
    @Index(name = "idx_notif_tracking_id", columnList = "relatedTrackingId")
})
public class Notification {

    @Id
    @Column(length = 64, nullable = false)
    private String id;

    @Column(length = 64)
    private String userId;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(nullable = false, length = 1000)
    private String message;

    @Column(nullable = false, length = 50)
    private String type = "status_update"; // status_update, assignment, booking, alert, system

    @Column(nullable = false, length = 30)
    private String targetRole = "all"; // customer, courier, admin, all

    @Column(length = 32)
    private String relatedTrackingId;

    @Column(name = "is_read", nullable = false)
    private boolean read = false;

    @Column(nullable = false, length = 50)
    private String timestamp;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    public Notification() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getTargetRole() { return targetRole; }
    public void setTargetRole(String targetRole) { this.targetRole = targetRole; }

    public String getRelatedTrackingId() { return relatedTrackingId; }
    public void setRelatedTrackingId(String relatedTrackingId) { this.relatedTrackingId = relatedTrackingId; }

    public boolean isRead() { return read; }
    public void setRead(boolean read) { this.read = read; }

    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
