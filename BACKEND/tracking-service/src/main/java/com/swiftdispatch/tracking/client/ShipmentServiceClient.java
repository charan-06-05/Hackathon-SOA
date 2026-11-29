package com.swiftdispatch.tracking.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Component
public class ShipmentServiceClient {

    private static final Logger log = LoggerFactory.getLogger(ShipmentServiceClient.class);
    private static final String SHIPMENT_SERVICE_URL = "http://SHIPMENT-SERVICE/api/shipments";

    @Autowired
    private RestTemplate restTemplate;

    public Map<String, Object> getShipmentDetails(String trackingId) {
        try {
            ResponseEntity<Map<String, Object>> res = restTemplate.exchange(
                    SHIPMENT_SERVICE_URL + "/track/" + trackingId,
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<Map<String, Object>>() {}
            );
            return res.getBody();
        } catch (Exception e) {
            log.warn("Could not retrieve shipment details from shipment-service for {}: {}", trackingId, e.getMessage());
            return null;
        }
    }

    public void syncStatusToShipment(String trackingId, String status, String location, Double lat, Double lng) {
        try {
            Map<String, Object> body = Map.of(
                    "status", status,
                    "location", location != null ? location : "",
                    "lat", lat != null ? lat : 0.0,
                    "lng", lng != null ? lng : 0.0
            );
            restTemplate.put(SHIPMENT_SERVICE_URL + "/" + trackingId + "/status", body);
        } catch (Exception e) {
            log.warn("Could not sync status to shipment-service for {}: {}", trackingId, e.getMessage());
        }
    }

    public void syncEtaToShipment(String trackingId, String estimatedDeliveryTime, String delayStatus, Integer delayMinutes, Double remainingDistanceKm, Double estimatedSpeedKmph, String delayReason) {
        try {
            java.util.Map<String, Object> body = new java.util.HashMap<>();
            body.put("estimatedDeliveryTime", estimatedDeliveryTime);
            body.put("delayStatus", delayStatus);
            body.put("delayMinutes", delayMinutes != null ? delayMinutes : 0);
            body.put("remainingDistanceKm", remainingDistanceKm != null ? remainingDistanceKm : 0.0);
            body.put("estimatedSpeedKmph", estimatedSpeedKmph != null ? estimatedSpeedKmph : 45.0);
            body.put("delayReason", delayReason);

            restTemplate.put(SHIPMENT_SERVICE_URL + "/" + trackingId + "/eta", body);
            log.info("Synced dynamic ETA to shipment-service for {}: ETA={}, status={}", trackingId, estimatedDeliveryTime, delayStatus);
        } catch (Exception e) {
            log.warn("Could not sync ETA to shipment-service for {}: {}", trackingId, e.getMessage());
        }
    }
}
