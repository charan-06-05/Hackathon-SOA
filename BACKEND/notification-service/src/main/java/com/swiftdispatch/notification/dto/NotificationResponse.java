package com.swiftdispatch.notification.dto;

import com.swiftdispatch.notification.model.Notification;

public class NotificationResponse {
    private String id;
    private String title;
    private String message;
    private String timestamp;
    private boolean read;
    private String type;
    private String targetRole;
    private String relatedTrackingId;
    private String userId;

    public NotificationResponse() {}

    public static NotificationResponse fromEntity(Notification n) {
        NotificationResponse res = new NotificationResponse();
        res.id = n.getId();
        res.title = n.getTitle();
        res.message = n.getMessage();
        res.timestamp = n.getTimestamp();
        res.read = n.isRead();
        res.type = n.getType();
        res.targetRole = n.getTargetRole();
        res.relatedTrackingId = n.getRelatedTrackingId();
        res.userId = n.getUserId();
        return res;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getMessage() { return message; }
    public String getTimestamp() { return timestamp; }
    public boolean isRead() { return read; }
    public String getType() { return type; }
    public String getTargetRole() { return targetRole; }
    public String getRelatedTrackingId() { return relatedTrackingId; }
    public String getUserId() { return userId; }
}
