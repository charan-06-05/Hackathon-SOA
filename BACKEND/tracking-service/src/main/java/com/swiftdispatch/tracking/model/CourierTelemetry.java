package com.swiftdispatch.tracking.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "courier_telemetry", indexes = {
    @Index(name = "idx_telemetry_tracking_id", columnList = "trackingId"),
    @Index(name = "idx_telemetry_courier_id", columnList = "courierId")
})
public class CourierTelemetry {

    @Id
    @Column(length = 64, nullable = false)
    private String id;

    @Column(length = 64)
    private String courierId;

    @Column(nullable = false, length = 32)
    private String trackingId;

    @Column(nullable = false)
    private Double lat = 0.0;

    @Column(nullable = false)
    private Double lng = 0.0;

    @Column(length = 100)
    private String cityName;

    private Double speed = 0.0; // km/h
    private Integer battery = 100; // %

    @Column(length = 30)
    private String updateSource = "browser-gps";

    @Column(nullable = false)
    private Instant updatedAt = Instant.now();

    public CourierTelemetry() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getCourierId() { return courierId; }
    public void setCourierId(String courierId) { this.courierId = courierId; }

    public String getTrackingId() { return trackingId; }
    public void setTrackingId(String trackingId) { this.trackingId = trackingId; }

    public Double getLat() { return lat; }
    public void setLat(Double lat) { this.lat = lat; }

    public Double getLng() { return lng; }
    public void setLng(Double lng) { this.lng = lng; }

    public String getCityName() { return cityName; }
    public void setCityName(String cityName) { this.cityName = cityName; }

    public Double getSpeed() { return speed; }
    public void setSpeed(Double speed) { this.speed = speed; }

    public Integer getBattery() { return battery; }
    public void setBattery(Integer battery) { this.battery = battery; }

    public String getUpdateSource() { return updateSource; }
    public void setUpdateSource(String updateSource) { this.updateSource = updateSource; }

    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
