package com.swiftdispatch.shipment.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Component
public class NotificationClient {

    private static final Logger log = LoggerFactory.getLogger(NotificationClient.class);
    private static final String NOTIFICATION_SERVICE_URL = "http://NOTIFICATION-SERVICE/api/notifications";

    @Autowired
    private RestTemplate restTemplate;

    public void sendNotification(String title, String message, String type, String targetRole, String relatedTrackingId, String userId) {
        try {
            Map<String, Object> body = new HashMap<>();
            body.put("title", title);
            body.put("message", message);
            body.put("type", type);
            body.put("targetRole", targetRole);
            body.put("relatedTrackingId", relatedTrackingId);
            body.put("userId", userId);

            restTemplate.postForObject(NOTIFICATION_SERVICE_URL, body, Void.class);
        } catch (Exception e) {
            log.warn("Could not dispatch notification to notification-service: {}", e.getMessage());
        }
    }
}
