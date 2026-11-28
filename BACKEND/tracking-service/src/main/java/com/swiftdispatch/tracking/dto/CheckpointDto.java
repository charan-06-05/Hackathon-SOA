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
    public String getStatus() { return status; }
    public String getTitle() { return title; }
    public String getLocation() { return location; }
    public String getTimestamp() { return timestamp; }
    public String getDescription() { return description; }
    public boolean isCompleted() { return isCompleted; }
    public boolean isCurrent() { return isCurrent; }
    public Double getLat() { return lat; }
    public Double getLng() { return lng; }
    public String getSourceType() { return sourceType; }
}
