package com.swiftdispatch.tracking.service;

import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

/**
 * Smart Delivery ETA and Delay Detection Service.
 * Calculates dynamic estimated delivery time using live GPS coordinates, destination coordinates,
 * road curvature factor, priority speed, and detects delays against guaranteed SLA dates.
 */
@Component
public class SmartEtaCalculator {

    private static final double EARTH_RADIUS_KM = 6371.0;
    private static final double ROAD_FACTOR = 1.25; // 25% road distance routing factor
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public static class EtaResult {
        private String estimatedDeliveryTime;
        private String guaranteedDeliveryDate;
        private String delayStatus; // ON_TIME, POTENTIAL_DELAY, DELAYED
        private int delayMinutes;
        private double remainingDistanceKm;
        private double estimatedSpeedKmph;
        private String delayReason;
        private boolean delayed;

        public EtaResult() {}

        public String getEstimatedDeliveryTime() { return estimatedDeliveryTime; }
        public void setEstimatedDeliveryTime(String estimatedDeliveryTime) { this.estimatedDeliveryTime = estimatedDeliveryTime; }

        public String getGuaranteedDeliveryDate() { return guaranteedDeliveryDate; }
        public void setGuaranteedDeliveryDate(String guaranteedDeliveryDate) { this.guaranteedDeliveryDate = guaranteedDeliveryDate; }

        public String getDelayStatus() { return delayStatus; }
        public void setDelayStatus(String delayStatus) { this.delayStatus = delayStatus; }

        public int getDelayMinutes() { return delayMinutes; }
        public void setDelayMinutes(int delayMinutes) { this.delayMinutes = delayMinutes; }

        public double getRemainingDistanceKm() { return remainingDistanceKm; }
        public void setRemainingDistanceKm(double remainingDistanceKm) { this.remainingDistanceKm = remainingDistanceKm; }

        public double getEstimatedSpeedKmph() { return estimatedSpeedKmph; }
        public void setEstimatedSpeedKmph(double estimatedSpeedKmph) { this.estimatedSpeedKmph = estimatedSpeedKmph; }

        public String getDelayReason() { return delayReason; }
        public void setDelayReason(String delayReason) { this.delayReason = delayReason; }

        public boolean isDelayed() { return delayed; }
        public void setDelayed(boolean delayed) { this.delayed = delayed; }
    }

    /**
     * Calculate geodesic distance with road curvature factor (Haversine formula)
     */
    public double calculateDistanceKm(Double lat1, Double lon1, Double lat2, Double lon2) {
        if (lat1 == null || lon1 == null || lat2 == null || lon2 == null) {
            return 0.0;
        }
        if (lat1 == 0.0 && lon1 == 0.0 && lat2 == 0.0 && lon2 == 0.0) {
            return 0.0;
        }

        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        double straightDistance = EARTH_RADIUS_KM * c;

        return Math.round(straightDistance * ROAD_FACTOR * 10.0) / 10.0;
    }

    /**
     * Compute dynamic ETA and delay metrics
     */
    public EtaResult computeEta(Double currentLat, Double currentLng,
                                Double destLat, Double destLng,
                                String priority, String expectedDeliveryDate,
                                Double observedSpeed) {
        EtaResult result = new EtaResult();
        result.setGuaranteedDeliveryDate(expectedDeliveryDate != null ? expectedDeliveryDate : LocalDate.now().plusDays(2).toString());

        double distance = calculateDistanceKm(currentLat, currentLng, destLat, destLng);
        result.setRemainingDistanceKm(distance);

        // Determine travel speed based on priority and observed telemetry
        double speed = 45.0; // standard default 45 km/h
        if ("OVERNIGHT".equalsIgnoreCase(priority)) {
            speed = 65.0;
        } else if ("EXPRESS".equalsIgnoreCase(priority)) {
            speed = 55.0;
        } else if (observedSpeed != null && observedSpeed > 15.0) {
            speed = Math.max(observedSpeed, 40.0);
        }
        result.setEstimatedSpeedKmph(speed);

        // Calculate hours and ETA
        double hours = distance > 0 ? (distance / speed) : 1.0;
        // Add 30 mins hub processing margin
        long totalMinutes = (long) (hours * 60) + 30;
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime dynamicEta = now.plusMinutes(totalMinutes);
        result.setEstimatedDeliveryTime(dynamicEta.format(FORMATTER));

        // Compare against guaranteed deadline
        LocalDateTime guaranteedDeadline;
        try {
            if (expectedDeliveryDate != null && expectedDeliveryDate.contains("T")) {
                guaranteedDeadline = LocalDateTime.parse(expectedDeliveryDate, DateTimeFormatter.ISO_DATE_TIME);
            } else if (expectedDeliveryDate != null && expectedDeliveryDate.length() == 10) {
                guaranteedDeadline = LocalDate.parse(expectedDeliveryDate).atTime(23, 59, 59);
            } else {
                guaranteedDeadline = now.plusDays(2).withHour(23).withMinute(59);
            }
        } catch (Exception e) {
            guaranteedDeadline = now.plusDays(2).withHour(23).withMinute(59);
        }

        if (dynamicEta.isAfter(guaranteedDeadline)) {
            int delayMins = (int) ChronoUnit.MINUTES.between(guaranteedDeadline, dynamicEta);
            result.setDelayStatus("DELAYED");
            result.setDelayMinutes(delayMins);
            int delayHours = delayMins / 60;
            int remMins = delayMins % 60;
            result.setDelayReason("Transit delay: live ETA exceeds promised delivery window by " + delayHours + "h " + remMins + "m");
            result.setDelayed(true);
        } else if (ChronoUnit.HOURS.between(dynamicEta, guaranteedDeadline) <= 2) {
            result.setDelayStatus("POTENTIAL_DELAY");
            result.setDelayMinutes(0);
            result.setDelayReason("Tight transit window: current speed indicates potential delay if conditions worsen");
            result.setDelayed(true);
        } else {
            result.setDelayStatus("ON_TIME");
            result.setDelayMinutes(0);
            result.setDelayReason("On schedule - moving within normal operational window");
            result.setDelayed(false);
        }

        return result;
    }
}
