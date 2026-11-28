package com.swiftdispatch.shipment.client;

import com.swiftdispatch.shipment.dto.TrackingCheckpointDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@Component
public class TrackingClient {

    private static final Logger log = LoggerFactory.getLogger(TrackingClient.class);
    private static final String TRACKING_SERVICE_URL = "http://TRACKING-SERVICE/api/tracking";

    @Autowired
    private RestTemplate restTemplate;

    public void initializeTracking(String trackingId, String initialLocation, Double lat, Double lng) {
        try {
            Map<String, Object> body = Map.of(
                    "trackingId", trackingId,
                    "location", initialLocation,
                    "lat", lat != null ? lat : 0.0,
                    "lng", lng != null ? lng : 0.0,
                    "title", "Shipment Booked",
                    "description", "Order created and awaiting courier pickup at origin hub."
            );
            restTemplate.postForObject(TRACKING_SERVICE_URL + "/" + trackingId + "/checkpoint", body, Void.class);
        } catch (Exception e) {
            log.warn("Could not notify tracking-service for {}: {}", trackingId, e.getMessage());
        }
    }

    public void updateStatusCheckpoint(String trackingId, String status, String location, String description, Double lat, Double lng) {
        try {
            Map<String, Object> body = Map.of(
                    "status", status,
                    "location", location != null ? location : "In Transit Hub",
                    "description", description != null ? description : "Status updated to " + status,
                    "lat", lat != null ? lat : 0.0,
                    "lng", lng != null ? lng : 0.0
            );
            restTemplate.postForObject(TRACKING_SERVICE_URL + "/" + trackingId + "/checkpoint", body, Void.class);
        } catch (Exception e) {
            log.warn("Could not notify tracking-service checkpoint update for {}: {}", trackingId, e.getMessage());
        }
    }

    public List<TrackingCheckpointDto> getCheckpoints(String trackingId) {
        try {
            ResponseEntity<List<TrackingCheckpointDto>> res = restTemplate.exchange(
                    TRACKING_SERVICE_URL + "/" + trackingId + "/history",
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<List<TrackingCheckpointDto>>() {}
            );
            return res.getBody() != null ? res.getBody() : Collections.emptyList();
        } catch (Exception e) {
            log.debug("Tracking service unavailable for checkpoints: {}", e.getMessage());
            return Collections.emptyList();
        }
    }
}
