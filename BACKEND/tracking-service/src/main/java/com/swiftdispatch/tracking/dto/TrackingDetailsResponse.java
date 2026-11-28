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
}
