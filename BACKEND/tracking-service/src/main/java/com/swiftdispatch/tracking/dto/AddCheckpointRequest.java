package com.swiftdispatch.tracking.dto;

import jakarta.validation.constraints.NotBlank;

public class AddCheckpointRequest {

    private String trackingId;
    private String status;
    private String title;

    @NotBlank(message = "Location is required")
    private String location;

    private String description;
    private String timestamp;
    private Double lat = 0.0;
    private Double lng = 0.0;
    private String sourceType = "manual-courier";
    private boolean completed = true;

    public AddCheckpointRequest() {}

    public String getTrackingId() { return trackingId; }
    public void setTrackingId(String trackingId) { this.trackingId = trackingId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getTitle() {
        return (title != null && !title.isBlank()) ? title : (status != null ? status : "Checkpoint");
    }
    public void setTitle(String title) { this.title = title; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }

    public Double getLat() { return lat; }
    public void setLat(Double lat) { this.lat = lat; }

    public Double getLng() { return lng; }
    public void setLng(Double lng) { this.lng = lng; }

    public String getSourceType() { return sourceType; }
    public void setSourceType(String sourceType) { this.sourceType = sourceType; }

    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }
}
