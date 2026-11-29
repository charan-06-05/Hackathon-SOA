package com.swiftdispatch.shipment.dto;

public class UpdateEtaRequest {
    private String estimatedDeliveryTime;
    private String delayStatus;
    private Integer delayMinutes;
    private Double remainingDistanceKm;
    private Double estimatedSpeedKmph;
    private String delayReason;

    public UpdateEtaRequest() {}

    public UpdateEtaRequest(String estimatedDeliveryTime, String delayStatus, Integer delayMinutes, Double remainingDistanceKm, Double estimatedSpeedKmph, String delayReason) {
        this.estimatedDeliveryTime = estimatedDeliveryTime;
        this.delayStatus = delayStatus;
        this.delayMinutes = delayMinutes;
        this.remainingDistanceKm = remainingDistanceKm;
        this.estimatedSpeedKmph = estimatedSpeedKmph;
        this.delayReason = delayReason;
    }

    public String getEstimatedDeliveryTime() { return estimatedDeliveryTime; }
    public void setEstimatedDeliveryTime(String estimatedDeliveryTime) { this.estimatedDeliveryTime = estimatedDeliveryTime; }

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
}
