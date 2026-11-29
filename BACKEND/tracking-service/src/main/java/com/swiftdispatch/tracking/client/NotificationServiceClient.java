package com.swiftdispatch.tracking.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Component
public class NotificationServiceClient {

    private static final Logger log = LoggerFactory.getLogger(NotificationServiceClient.class);
    private static final String NOTIFICATION_SERVICE_URL = "http://NOTIFICATION-SERVICE/api/notifications";

    @Autowired
    private RestTemplate restTemplate;

    public void sendMilestoneAlert(String trackingId, String status, String location) {
        try {
            Map<String, Object> body = new HashMap<>();
            body.put("title", "Delivery Status Update: " + trackingId);
            body.put("message", "Shipment " + trackingId + " is now " + status + (location != null ? " at " + location : "") + ".");
            body.put("type", "status_update");
            body.put("targetRole", "all");
            body.put("relatedTrackingId", trackingId);

            restTemplate.postForObject(NOTIFICATION_SERVICE_URL, body, Void.class);
        } catch (Exception e) {
            log.warn("Could not dispatch notification to notification-service for {}: {}", trackingId, e.getMessage());
        }
    }

    public void sendDelayAlert(String trackingId, String delayStatus, int delayMinutes, String newEta, String customerId, String reason) {
        try {
            Map<String, Object> body = new HashMap<>();
            body.put("title", "⚠️ Delivery Delay Alert: " + trackingId);
            body.put("message", "Shipment " + trackingId + " is running behind schedule (" + reason + "). New Estimated Delivery: " + newEta + ".");
            body.put("type", "delay_alert");
            body.put("targetRole", "customer");
            body.put("relatedTrackingId", trackingId);
            if (customerId != null) {
                body.put("userId", customerId);
            }

            restTemplate.postForObject(NOTIFICATION_SERVICE_URL, body, Void.class);
            log.info("Dispatched delay alert to notification-service for trackingId={}", trackingId);
        } catch (Exception e) {
            log.warn("Could not dispatch delay alert to notification-service for {}: {}", trackingId, e.getMessage());
        }
    }
}
