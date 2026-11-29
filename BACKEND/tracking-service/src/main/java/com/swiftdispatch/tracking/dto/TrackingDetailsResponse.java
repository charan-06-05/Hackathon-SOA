package com.swiftdispatch.tracking.dto;

import java.util.List;
import java.util.Map;

public class TrackingDetailsResponse {
    private String trackingId;
    private String currentStatus;
    private String lastLocation;
    private Double currentLat;
    private Double currentLng;
    private String lastUpdated;
    private String source;
    private List<CheckpointDto> checkpoints;
    private Map<String, Object> shipmentInfo;

    private String estimatedDeliveryTime;
    private String guaranteedDeliveryDate;
    private String delayStatus = "ON_TIME";
    private Integer delayMinutes = 0;
    private Double remainingDistanceKm = 0.0;
    private Double estimatedSpeedKmph = 45.0;
    private String delayReason = "On schedule";
    private boolean isDelayed = false;

    public TrackingDetailsResponse() {}

    public String getTrackingId() { return trackingId; }
    public void setTrackingId(String trackingId) { this.trackingId = trackingId; }

    public String getCurrentStatus() { return currentStatus; }
    public void setCurrentStatus(String currentStatus) { this.currentStatus = currentStatus; }

    public String getLastLocation() { return lastLocation; }
    public void setLastLocation(String lastLocation) { this.lastLocation = lastLocation; }

    public Double getCurrentLat() { return currentLat; }
    public void setCurrentLat(Double currentLat) { this.currentLat = currentLat; }

    public Double getCurrentLng() { return currentLng; }
    public void setCurrentLng(Double currentLng) { this.currentLng = currentLng; }

    public String getLastUpdated() { return lastUpdated; }
    public void setLastUpdated(String lastUpdated) { this.lastUpdated = lastUpdated; }

    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }

    public List<CheckpointDto> getCheckpoints() { return checkpoints; }
    public void setCheckpoints(List<CheckpointDto> checkpoints) { this.checkpoints = checkpoints; }

    public Map<String, Object> getShipmentInfo() { return shipmentInfo; }
    public void setShipmentInfo(Map<String, Object> shipmentInfo) { this.shipmentInfo = shipmentInfo; }

    public String getEstimatedDeliveryTime() { return estimatedDeliveryTime; }
    public void setEstimatedDeliveryTime(String estimatedDeliveryTime) { this.estimatedDeliveryTime = estimatedDeliveryTime; }

    public String getGuaranteedDeliveryDate() { return guaranteedDeliveryDate; }
    public void setGuaranteedDeliveryDate(String guaranteedDeliveryDate) { this.guaranteedDeliveryDate = guaranteedDeliveryDate; }

    public String getDelayStatus() { return delayStatus; }
    public void setDelayStatus(String delayStatus) { this.delayStatus = delayStatus; }

    public Integer getDelayMinutes() { return delayMinutes; }
    public void setDelayMinutes(Integer delayMinutes) { this.delayMinutes = delayMinutes; }

    public Double getRemainingDistanceKm() { return remainingDistanceKm; }
    public void setRemainingDistanceKm(Double remainingDistanceKm) { this.remainingDistanceKm = remainingDistanceKm; }

    public Double getEstimatedSpeedKmph() { return estimatedSpeedKmph; }
    public void setEstimatedSpeedKmph(Double estimatedSpeedKmph) { this.estimatedSpeedKmph = estimatedSpeedKmph; }

    public String getDelayReason() { return delayReason; }
    public void setDelayReason(String delayReason) { this.delayReason = delayReason; }

    public boolean isDelayed() { return isDelayed; }
    public void setDelayed(boolean delayed) { this.isDelayed = delayed; }
}
