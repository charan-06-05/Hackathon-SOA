package com.swiftdispatch.tracking.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "tracking_checkpoints", indexes = {
    @Index(name = "idx_checkpoint_tracking_id", columnList = "trackingId")
})
public class TrackingCheckpoint {

    @Id
    @Column(length = 64, nullable = false)
    private String id;

    @Column(nullable = false, length = 32)
    private String trackingId;

    @Column(nullable = false, length = 50)
    private String status;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(nullable = false, length = 150)
    private String location;

    @Column(nullable = false, length = 50)
    private String timestamp;

    @Column(length = 500)
    private String description;

    @Column(nullable = false)
    private boolean isCompleted = true;

    @Column(nullable = false)
    private boolean isCurrent = false;

    private Double lat = 0.0;
    private Double lng = 0.0;

    @Column(length = 30)
    private String sourceType = "simulated";

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    public TrackingCheckpoint() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTrackingId() { return trackingId; }
    public void setTrackingId(String trackingId) { this.trackingId = trackingId; }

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

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
