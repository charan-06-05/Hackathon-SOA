package com.swiftdispatch.tracking.service;

import com.swiftdispatch.tracking.client.NotificationServiceClient;
import com.swiftdispatch.tracking.client.ShipmentServiceClient;
import com.swiftdispatch.tracking.dto.*;
import com.swiftdispatch.tracking.model.CourierTelemetry;
import com.swiftdispatch.tracking.model.TrackingCheckpoint;
import com.swiftdispatch.tracking.repository.CourierTelemetryRepository;
import com.swiftdispatch.tracking.repository.TrackingCheckpointRepository;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class TrackingService {

    private static final Logger log = LoggerFactory.getLogger(TrackingService.class);

    @Autowired
    private TrackingCheckpointRepository checkpointRepository;

    @Autowired
    private CourierTelemetryRepository telemetryRepository;

    @Autowired
    private ShipmentServiceClient shipmentClient;

    @Autowired
    private NotificationServiceClient notificationClient;

    @Autowired
    private SmartEtaCalculator etaCalculator;

    @PostConstruct
    public void seedInitialDemoCheckpoints() {
        if (checkpointRepository.count() == 0) {
            log.info("Seeding initial SwiftDispatch demo tracking checkpoints in PostgreSQL...");

            // 1. SWD-8942-IN (Out for Delivery)
            seedCheckpoint("SWD-8942-IN", "Order Confirmed", "Mumbai Logistics Center", "Order confirmed and verified.", true, false, 19.0760, 72.8777, "Yesterday, 09:30 AM");
            seedCheckpoint("SWD-8942-IN", "Package Picked Up", "Andheri Hub, Mumbai", "Picked up by courier Suresh Kumar.", true, false, 19.1136, 72.8697, "Yesterday, 02:15 PM");
            seedCheckpoint("SWD-8942-IN", "In Transit", "Central Air Cargo Terminal, Mumbai", "Dispatched to Destination Transit Hub.", true, false, 19.0896, 72.8656, "Yesterday, 08:45 PM");
            seedCheckpoint("SWD-8942-IN", "Arrived at Sorting Facility", "Gurugram Central Hub", "Package sorted for last-mile delivery.", true, false, 28.4595, 77.0266, "Today, 06:10 AM");
            seedCheckpoint("SWD-8942-IN", "Out for Delivery", "Sector 29, Gurugram", "Courier Suresh Kumar is en route with your package.", true, true, 28.4650, 77.0500, "Today, 09:20 AM");

            // 2. SWD-3180-IN (In Transit)
            seedCheckpoint("SWD-3180-IN", "Order Confirmed", "Ahmedabad Branch Office", "Shipment booking confirmed.", true, false, 23.0225, 72.5714, "2 days ago, 11:00 AM");
            seedCheckpoint("SWD-3180-IN", "Picked Up", "Navrangpura Sorting Facility", "Collected from sender.", true, false, 23.0373, 72.5613, "2 days ago, 04:30 PM");
            seedCheckpoint("SWD-3180-IN", "In Transit", "Pune Central Hub", "Consolidated in multi-axle freight carrier.", true, true, 18.5204, 73.8567, "Today, 04:15 AM");

            // 3. SWD-7705-IN (Pending)
            seedCheckpoint("SWD-7705-IN", "Order Booked", "Kolkata Salt Lake Hub", "Awaiting courier assignment.", true, true, 22.5726, 88.3639, "Today, 10:00 AM");

            log.info("Demo tracking checkpoints seeded successfully.");
        }
    }

    private void seedCheckpoint(String trackingId, String title, String location, String desc, boolean completed, boolean current, Double lat, Double lng, String time) {
        TrackingCheckpoint cp = new TrackingCheckpoint();
        cp.setId("chk-" + UUID.randomUUID().toString().substring(0, 8));
        cp.setTrackingId(trackingId);
        cp.setTitle(title);
        cp.setStatus(title);
        cp.setLocation(location);
        cp.setDescription(desc);
        cp.setCompleted(completed);
        cp.setCurrent(current);
        cp.setLat(lat);
        cp.setLng(lng);
        cp.setTimestamp(time);
        cp.setSourceType("simulated");
        checkpointRepository.save(cp);
    }

    /**
     * Add new milestone checkpoint
     */
    @Transactional
    public CheckpointDto addCheckpoint(String trackingId, AddCheckpointRequest req) {
        // Mark all prior checkpoints for this trackingId as not current
        List<TrackingCheckpoint> prior = checkpointRepository.findByTrackingIdIgnoreCaseOrderByCreatedAtAsc(trackingId);
        for (TrackingCheckpoint p : prior) {
            p.setCurrent(false);
            checkpointRepository.save(p);
        }

        TrackingCheckpoint cp = new TrackingCheckpoint();
        cp.setId("chk-" + UUID.randomUUID().toString().substring(0, 8));
        cp.setTrackingId(trackingId.toUpperCase().trim());
        cp.setStatus(req.getStatus() != null ? req.getStatus() : req.getTitle());
        cp.setTitle(req.getTitle());
        cp.setLocation(req.getLocation());
        cp.setDescription(req.getDescription());
        cp.setTimestamp(req.getTimestamp() != null ? req.getTimestamp() : LocalDateTime.now().format(DateTimeFormatter.ofPattern("MMM dd, yyyy, hh:mm a")));
        cp.setCompleted(req.isCompleted());
        cp.setCurrent(true);
        cp.setLat(req.getLat());
        cp.setLng(req.getLng());
        cp.setSourceType(req.getSourceType() != null ? req.getSourceType() : "manual-courier");

        TrackingCheckpoint saved = checkpointRepository.save(cp);

        // Update telemetry location
        if (req.getLat() != null && req.getLng() != null) {
            updateCourierLocation(trackingId, req.getLat(), req.getLng(), req.getLocation(), null, "manual-courier");
        } else {
            recalculateAndSyncEta(trackingId, cp.getLat(), cp.getLng(), null);
        }

        // Notify Notification Service
        notificationClient.sendMilestoneAlert(trackingId, cp.getStatus(), cp.getLocation());

        log.info("Checkpoint added: trackingId={}, title={}, location={}", trackingId, req.getTitle(), req.getLocation());
        return CheckpointDto.fromEntity(saved);
    }

    /**
     * Update courier GPS telemetry location
     */
    @Transactional
    public CourierTelemetry updateCourierLocation(String trackingId, Double lat, Double lng, String cityName, String courierId, String source) {
        CourierTelemetry tel = new CourierTelemetry();
        tel.setId("tel-" + UUID.randomUUID().toString().substring(0, 8));
        tel.setTrackingId(trackingId.toUpperCase().trim());
        tel.setCourierId(courierId);
        tel.setLat(lat);
        tel.setLng(lng);
        tel.setCityName(cityName);
        tel.setUpdateSource(source != null ? source : "browser-gps");
        tel.setUpdatedAt(java.time.Instant.now());

        CourierTelemetry saved = telemetryRepository.save(tel);
        recalculateAndSyncEta(trackingId, lat, lng, tel.getSpeed());
        return saved;
    }

    /**
     * Update delivery status (e.g. Out for Delivery, Delivered)
     */
    @Transactional
    public CheckpointDto updateStatus(String trackingId, String status, String location, String description, Double lat, Double lng) {
        AddCheckpointRequest req = new AddCheckpointRequest();
        req.setStatus(status);
        req.setTitle(status);
        req.setLocation(location != null ? location : "In Transit Hub");
        req.setDescription(description != null ? description : "Status updated to " + status);
        req.setLat(lat != null ? lat : 0.0);
        req.setLng(lng != null ? lng : 0.0);
        req.setCompleted(true);

        CheckpointDto checkpoint = addCheckpoint(trackingId, req);

        // Synchronize status back to shipment-service
        shipmentClient.syncStatusToShipment(trackingId, status, location, lat, lng);

        return checkpoint;
    }

    /**
     * Get checkpoint history timeline
     */
    public List<CheckpointDto> getCheckpointHistory(String trackingId) {
        return checkpointRepository.findByTrackingIdIgnoreCaseOrderByCreatedAtAsc(trackingId).stream()
                .map(CheckpointDto::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Full tracking details combining local checkpoints with shipment service info
     */
    public TrackingDetailsResponse getTrackingDetails(String trackingId) {
        String cleanId = trackingId.toUpperCase().trim();
        List<CheckpointDto> checkpoints = getCheckpointHistory(cleanId);

        TrackingDetailsResponse res = new TrackingDetailsResponse();
        res.setTrackingId(cleanId);
        res.setCheckpoints(checkpoints);

        // Get latest telemetry coordinates
        Optional<CourierTelemetry> telOpt = telemetryRepository.findTopByTrackingIdIgnoreCaseOrderByUpdatedAtDesc(cleanId);
        if (telOpt.isPresent()) {
            CourierTelemetry tel = telOpt.get();
            res.setCurrentLat(tel.getLat());
            res.setCurrentLng(tel.getLng());
            res.setLastLocation(tel.getCityName());
            res.setLastUpdated(tel.getUpdatedAt().toString());
            res.setSource(tel.getUpdateSource());
        } else if (!checkpoints.isEmpty()) {
            CheckpointDto last = checkpoints.get(checkpoints.size() - 1);
            res.setCurrentLat(last.getLat());
            res.setCurrentLng(last.getLng());
            res.setLastLocation(last.getLocation());
            res.setLastUpdated(last.getTimestamp());
            res.setSource(last.getSourceType());
        }

        if (!checkpoints.isEmpty()) {
            res.setCurrentStatus(checkpoints.get(checkpoints.size() - 1).getStatus());
        } else {
            res.setCurrentStatus("Pending");
        }

        // Fetch shipment metadata from shipment-service
        Map<String, Object> shipmentData = shipmentClient.getShipmentDetails(cleanId);
        Double destLat = null, destLng = null;
        String priority = "STANDARD";
        String expectedDelivery = null;

        if (shipmentData != null) {
            res.setShipmentInfo(shipmentData);
            if (shipmentData.get("receiver") instanceof Map<?, ?> rMap) {
                if (rMap.get("lat") instanceof Number n) destLat = n.doubleValue();
                if (rMap.get("lng") instanceof Number n) destLng = n.doubleValue();
            }
            if (shipmentData.get("package") instanceof Map<?, ?> pMap) {
                if (pMap.get("priority") != null) priority = pMap.get("priority").toString();
            }
            if (shipmentData.get("expectedDelivery") != null) {
                expectedDelivery = shipmentData.get("expectedDelivery").toString();
            }
        }

        // Run Smart ETA Calculator
        if (etaCalculator != null) {
            SmartEtaCalculator.EtaResult eta = etaCalculator.computeEta(
                    res.getCurrentLat(), res.getCurrentLng(),
                    destLat, destLng,
                    priority, expectedDelivery,
                    null
            );

            res.setEstimatedDeliveryTime(eta.getEstimatedDeliveryTime());
            res.setGuaranteedDeliveryDate(eta.getGuaranteedDeliveryDate());
            res.setDelayStatus(eta.getDelayStatus());
            res.setDelayMinutes(eta.getDelayMinutes());
            res.setRemainingDistanceKm(eta.getRemainingDistanceKm());
            res.setEstimatedSpeedKmph(eta.getEstimatedSpeedKmph());
            res.setDelayReason(eta.getDelayReason());
            res.setDelayed(eta.isDelayed());
        }

        return res;
    }

    public void recalculateAndSyncEta(String trackingId, Double currentLat, Double currentLng, Double speed) {
        try {
            Map<String, Object> shipmentData = shipmentClient.getShipmentDetails(trackingId);
            if (shipmentData == null || etaCalculator == null) return;

            Double destLat = null, destLng = null;
            String priority = "STANDARD";
            String expectedDelivery = null;
            String customerId = null;

            if (shipmentData.get("receiver") instanceof Map<?, ?> rMap) {
                if (rMap.get("lat") instanceof Number n) destLat = n.doubleValue();
                if (rMap.get("lng") instanceof Number n) destLng = n.doubleValue();
            }
            if (shipmentData.get("package") instanceof Map<?, ?> pMap) {
                if (pMap.get("priority") != null) priority = pMap.get("priority").toString();
            }
            if (shipmentData.get("expectedDelivery") != null) {
                expectedDelivery = shipmentData.get("expectedDelivery").toString();
            }
            if (shipmentData.get("customerId") != null) {
                customerId = shipmentData.get("customerId").toString();
            }

            SmartEtaCalculator.EtaResult eta = etaCalculator.computeEta(
                    currentLat, currentLng,
                    destLat, destLng,
                    priority, expectedDelivery,
                    speed
            );

            shipmentClient.syncEtaToShipment(
                    trackingId,
                    eta.getEstimatedDeliveryTime(),
                    eta.getDelayStatus(),
                    eta.getDelayMinutes(),
                    eta.getRemainingDistanceKm(),
                    eta.getEstimatedSpeedKmph(),
                    eta.getDelayReason()
            );

            if (eta.isDelayed()) {
                notificationClient.sendDelayAlert(
                        trackingId,
                        eta.getDelayStatus(),
                        eta.getDelayMinutes(),
                        eta.getEstimatedDeliveryTime(),
                        customerId,
                        eta.getDelayReason()
                );
            }
        } catch (Exception e) {
            log.warn("Could not calculate/sync ETA for {}: {}", trackingId, e.getMessage());
        }
    }
}
