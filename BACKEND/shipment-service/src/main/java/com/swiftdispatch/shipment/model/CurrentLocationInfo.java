package com.swiftdispatch.shipment.model;

import jakarta.persistence.Embeddable;

@Embeddable
public class CurrentLocationInfo {
    private String locationName = "Origin Hub";
    private Double currentLat = 0.0;
    private Double currentLng = 0.0;
    private String updatedAt;
    private String updateSource = "simulated";

    public CurrentLocationInfo() {}

    public CurrentLocationInfo(String locationName, Double currentLat, Double currentLng, String updatedAt, String updateSource) {
        this.locationName = locationName;
        this.currentLat = currentLat;
        this.currentLng = currentLng;
        this.updatedAt = updatedAt;
        this.updateSource = updateSource;
    }

    public String getLocationName() { return locationName; }
    public void setLocationName(String locationName) { this.locationName = locationName; }

    public Double getCurrentLat() { return currentLat; }
    public void setCurrentLat(Double currentLat) { this.currentLat = currentLat; }

    public Double getCurrentLng() { return currentLng; }
    public void setCurrentLng(Double currentLng) { this.currentLng = currentLng; }

    public String getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }

    public String getUpdateSource() { return updateSource; }
    public void setUpdateSource(String updateSource) { this.updateSource = updateSource; }
}
