package com.swiftdispatch.tracking.controller;

import com.swiftdispatch.tracking.dto.*;
import com.swiftdispatch.tracking.model.CourierTelemetry;
import com.swiftdispatch.tracking.service.TrackingService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tracking")
public class TrackingController {

    @Autowired
    private TrackingService trackingService;

    /**
     * Public tracking endpoint: Get current telemetry, status & full checkpoint history.
     * GET /api/tracking/{trackingId}
     */
    @GetMapping("/{trackingId}")
    public ResponseEntity<?> getTracking(@PathVariable("trackingId") String trackingId) {
        try {
            TrackingDetailsResponse response = trackingService.getTrackingDetails(trackingId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("success", false, "error", e.getMessage()));
        }
    }

    /**
     * Get checkpoint timeline history.
     * GET /api/tracking/{trackingId}/history
     */
    @GetMapping("/{trackingId}/history")
    public ResponseEntity<List<CheckpointDto>> getHistory(@PathVariable("trackingId") String trackingId) {
        return ResponseEntity.ok(trackingService.getCheckpointHistory(trackingId));
    }

    /**
     * Add new milestone checkpoint.
     * POST /api/tracking/{trackingId}/checkpoint
     */
    @PostMapping("/{trackingId}/checkpoint")
    public ResponseEntity<?> addCheckpoint(@PathVariable("trackingId") String trackingId, @Valid @RequestBody AddCheckpointRequest request) {
        try {
            CheckpointDto dto = trackingService.addCheckpoint(trackingId, request);
            return ResponseEntity.status(HttpStatus.CREATED).body(dto);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("success", false, "error", e.getMessage()));
        }
    }

    /**
     * Update courier real-time GPS telemetry location.
     * POST /api/tracking/{trackingId}/location
     */
    @PostMapping("/{trackingId}/location")
    public ResponseEntity<?> updateLocation(@PathVariable("trackingId") String trackingId, @Valid @RequestBody UpdateLocationRequest request) {
        try {
            CourierTelemetry tel = trackingService.updateCourierLocation(
                    trackingId,
                    request.getLat(),
                    request.getLng(),
                    request.getCityName(),
                    request.getCourierId(),
                    request.getUpdateSource()
            );
            return ResponseEntity.ok(Map.of("success", true, "telemetryId", tel.getId(), "lat", tel.getLat(), "lng", tel.getLng()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("success", false, "error", e.getMessage()));
        }
    }

    /**
     * Update shipment delivery status stage.
     * POST /api/tracking/{trackingId}/status
     */
    @PostMapping("/{trackingId}/status")
    public ResponseEntity<?> updateStatus(
            @PathVariable("trackingId") String trackingId,
            @RequestParam(name = "status") String status,
            @RequestParam(name = "location", required = false) String location,
            @RequestParam(name = "description", required = false) String description,
            @RequestParam(name = "lat", required = false) Double lat,
            @RequestParam(name = "lng", required = false) Double lng) {
        try {
            CheckpointDto dto = trackingService.updateStatus(trackingId, status, location, description, lat, lng);
            return ResponseEntity.ok(dto);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("success", false, "error", e.getMessage()));
        }
    }

    /**
     * Update shipment delivery status stage (PUT alias).
     * PUT /api/tracking/{trackingId}/status
     */
    @PutMapping("/{trackingId}/status")
    public ResponseEntity<?> updateStatusPut(
            @PathVariable("trackingId") String trackingId,
            @RequestParam(name = "status") String status,
            @RequestParam(name = "location", required = false) String location,
            @RequestParam(name = "description", required = false) String description,
            @RequestParam(name = "lat", required = false) Double lat,
            @RequestParam(name = "lng", required = false) Double lng) {
        return updateStatus(trackingId, status, location, description, lat, lng);
    }

    /**
     * Health check endpoint.
     * GET /api/tracking/health
     */
    @GetMapping("/health")
    public ResponseEntity<?> health() {
        return ResponseEntity.ok(Map.of("status", "UP", "service", "SwiftDispatch Tracking Service"));
    }
}
