package com.swiftdispatch.shipment.controller;

import com.swiftdispatch.shipment.dto.*;
import com.swiftdispatch.shipment.service.ShipmentService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/shipments")
public class ShipmentController {

    @Autowired
    private ShipmentService shipmentService;

    /**
     * Book new shipment (Customer / Admin).
     * POST /api/shipments
     */
    @PostMapping
    public ResponseEntity<?> createShipment(@Valid @RequestBody CreateShipmentRequest request, Authentication authentication) {
        try {
            String email = authentication != null ? authentication.getName() : "customer@swiftdispatch.io";
            ShipmentResponse created = shipmentService.createShipment(request, email);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("success", false, "error", e.getMessage()));
        }
    }

    /**
     * List all shipments with optional filters and role-based filtering.
     * GET /api/shipments?status=...&customerId=...&courierId=...
     */
    @GetMapping
    public ResponseEntity<List<ShipmentResponse>> getAllShipments(
            @RequestParam(name = "status", required = false) String status,
            @RequestParam(name = "customerId", required = false) String customerId,
            @RequestParam(name = "courierId", required = false) String courierId,
            Authentication authentication) {
        return ResponseEntity.ok(shipmentService.getAllShipments(status, customerId, courierId, authentication));
    }

    /**
     * Get shipment by internal ID or tracking ID.
     * GET /api/shipments/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getShipmentById(@PathVariable("id") String id, Authentication authentication) {
        try {
            return ResponseEntity.ok(shipmentService.getShipment(id, authentication));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("success", false, "error", e.getMessage()));
        }
    }

    /**
     * Public tracking endpoint (guest access).
     * GET /api/shipments/track/{trackingId}
     */
    @GetMapping("/track/{trackingId}")
    public ResponseEntity<?> trackShipment(@PathVariable("trackingId") String trackingId) {
        try {
            return ResponseEntity.ok(shipmentService.getShipment(trackingId));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("success", false, "error", e.getMessage()));
        }
    }

    /**
     * General shipment update with role-based validation.
     * PUT /api/shipments/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateShipment(
            @PathVariable("id") String id,
            @RequestBody UpdateShipmentRequest request,
            Authentication authentication) {
        try {
            return ResponseEntity.ok(shipmentService.updateShipment(id, request, authentication));
        } catch (IllegalArgumentException e) {
            boolean isNotFound = e.getMessage() != null && e.getMessage().toLowerCase().contains("not found");
            HttpStatus status = isNotFound ? HttpStatus.NOT_FOUND : HttpStatus.BAD_REQUEST;
            return ResponseEntity.status(status).body(Map.of("success", false, "error", e.getMessage()));
        }
    }

    /**
     * Partial shipment update (PATCH alias).
     * PATCH /api/shipments/{id}
     */
    @PatchMapping("/{id}")
    public ResponseEntity<?> patchShipment(
            @PathVariable("id") String id,
            @RequestBody UpdateShipmentRequest request,
            Authentication authentication) {
        return updateShipment(id, request, authentication);
    }

    /**
     * Update shipment delivery status.
     * PUT /api/shipments/{id}/status
     */
    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(@PathVariable("id") String id, @Valid @RequestBody UpdateShipmentStatusRequest request) {
        try {
            return ResponseEntity.ok(shipmentService.updateStatus(id, request));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("success", false, "error", e.getMessage()));
        }
    }

    /**
     * Update shipment delivery status (PATCH alias).
     * PATCH /api/shipments/{id}/status
     */
    @PatchMapping("/{id}/status")
    public ResponseEntity<?> patchStatus(@PathVariable("id") String id, @Valid @RequestBody UpdateShipmentStatusRequest request) {
        return updateStatus(id, request);
    }

    /**
     * Assign courier to shipment.
     * PUT /api/shipments/{id}/assign
     */
    @PutMapping("/{id}/assign")
    public ResponseEntity<?> assignCourier(@PathVariable("id") String id, @Valid @RequestBody AssignCourierRequest request) {
        try {
            return ResponseEntity.ok(shipmentService.assignCourier(id, request));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("success", false, "error", e.getMessage()));
        }
    }

    /**
     * Cancel shipment.
     * POST /api/shipments/{id}/cancel
     * PUT /api/shipments/{id}/cancel
     */
    @PostMapping("/{id}/cancel")
    public ResponseEntity<?> cancelShipment(@PathVariable("id") String id) {
        try {
            return ResponseEntity.ok(shipmentService.cancelShipment(id));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("success", false, "error", e.getMessage()));
        }
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<?> cancelShipmentPut(@PathVariable("id") String id) {
        return cancelShipment(id);
    }

    /**
     * Delete shipment (Admin only).
     * DELETE /api/shipments/{id}
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteShipment(@PathVariable("id") String id) {
        try {
            shipmentService.deleteShipment(id);
            return ResponseEntity.ok(Map.of("success", true, "message", "Shipment deleted successfully", "id", id));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("success", false, "error", e.getMessage()));
        }
    }

    /**
     * Get delayed shipments (Smart Delivery ETA & Delay Alert system).
     * GET /api/shipments/delayed
     */
    @GetMapping("/delayed")
    public ResponseEntity<List<ShipmentResponse>> getDelayedShipments(Authentication authentication) {
        return ResponseEntity.ok(shipmentService.getDelayedShipments(authentication));
    }

    /**
     * Update dynamic ETA and delay metrics (invoked by Tracking Service or Courier).
     * PUT /api/shipments/{id}/eta
     */
    @PutMapping("/{id}/eta")
    public ResponseEntity<?> updateEta(@PathVariable("id") String id, @RequestBody UpdateEtaRequest request) {
        try {
            return ResponseEntity.ok(shipmentService.updateEta(id, request));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("success", false, "error", e.getMessage()));
        }
    }

    /**
     * Health check endpoint.
     * GET /api/shipments/health
     */
    @GetMapping("/health")
    public ResponseEntity<?> health() {
        return ResponseEntity.ok(Map.of("status", "UP", "service", "SwiftDispatch Shipment Service"));
    }
}
