package com.swiftdispatch.tracking.dto;

import com.swiftdispatch.tracking.model.TrackingCheckpoint;

public class CheckpointDto {
    private String id;
    private String status;
    private String title;
    private String location;
    private String timestamp;
    private String description;
    private boolean isCompleted;
    private boolean isCurrent;
    private Double lat;
    private Double lng;
    private String sourceType;

    public CheckpointDto() {}

    public static CheckpointDto fromEntity(TrackingCheckpoint cp) {
        CheckpointDto dto = new CheckpointDto();
        dto.id = cp.getId();
        dto.status = cp.getStatus();
        dto.title = cp.getTitle();
        dto.location = cp.getLocation();
        dto.timestamp = cp.getTimestamp();
        dto.description = cp.getDescription();
        dto.isCompleted = cp.isCompleted();
        dto.isCurrent = cp.isCurrent();
        dto.lat = cp.getLat();
        dto.lng = cp.getLng();
        dto.sourceType = cp.getSourceType();
        return dto;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public boolean isCompleted() { return isCompleted; }
    public void setCompleted(boolean completed) { isCompleted = completed; }

    public boolean isCurrent() { return isCurrent; }
    public void setCurrent(boolean current) { isCurrent = current; }

    public Double getLat() { return lat; }
    public void setLat(Double lat) { this.lat = lat; }

    public Double getLng() { return lng; }
    public void setLng(Double lng) { this.lng = lng; }

    public String getSourceType() { return sourceType; }
    public void setSourceType(String sourceType) { this.sourceType = sourceType; }
}
