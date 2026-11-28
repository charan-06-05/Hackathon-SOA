package com.swiftdispatch.notification.dto;

import jakarta.validation.constraints.NotBlank;

public class CreateNotificationRequest {

    private String userId;

    @NotBlank(message = "Title is required")
    private String title;

    @NotBlank(message = "Message is required")
    private String message;

    private String type = "status_update";
    private String targetRole = "all";
    private String relatedTrackingId;

    public CreateNotificationRequest() {}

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
}
