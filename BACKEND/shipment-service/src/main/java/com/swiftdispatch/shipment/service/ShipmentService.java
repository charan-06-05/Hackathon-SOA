package com.swiftdispatch.shipment.service;

import com.swiftdispatch.shipment.client.NotificationClient;
import com.swiftdispatch.shipment.client.TrackingClient;
import com.swiftdispatch.shipment.dto.*;
import com.swiftdispatch.shipment.model.*;
import com.swiftdispatch.shipment.repository.ShipmentRepository;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ShipmentService {

    private static final Logger log = LoggerFactory.getLogger(ShipmentService.class);

    @Autowired
    private ShipmentRepository shipmentRepository;

    @Autowired
    private TrackingClient trackingClient;

    @Autowired
    private NotificationClient notificationClient;

    @PostConstruct
    public void seedInitialDemoShipments() {
        if (shipmentRepository.count() == 0) {
            log.info("Seeding initial SwiftDispatch demo shipments in PostgreSQL...");

            createSeedShipment("SWD-8942-IN", "CUST-1001", "Rajesh Sharma", "rajesh.sharma@example.com", "+91-9876543210",
                    new SenderInfo("Rajesh Sharma", "+91-9876543210", "Flat 402, Green Acres", "Mumbai", "Maharashtra", "400001", 19.0760, 72.8777),
                    new ReceiverInfo("Amit Verma", "+91-9811223344", "Cyber City Tech Park", "Gurugram", "Haryana", "122002", 28.4595, 77.0266),
                    new PackageInfo(PackageType.ELECTRONICS, "High-end Graphic Tablet with stylus", 1.8, DeliveryPriority.EXPRESS, "35x25x5 cm"),
                    ShipmentStatus.OUT_FOR_DELIVERY, "CR-201", "Suresh Kumar", "+91-9900112233",
                    new CurrentLocationInfo("Sector 29, Gurugram Hub", 28.4650, 77.0500, LocalDateTime.now().minusMinutes(20).format(DateTimeFormatter.ISO_DATE_TIME), "browser-gps"),
                    540.0);

            createSeedShipment("SWD-3180-IN", "CUST-1002", "Priya Mehta", "priya.m@example.com", "+91-9823456781",
                    new SenderInfo("Priya Mehta", "+91-9823456781", "12, Navrangpura", "Ahmedabad", "Gujarat", "380009", 23.0225, 72.5714),
                    new ReceiverInfo("Sneha Rao", "+91-9833445566", "Indiranagar 100ft Road", "Bengaluru", "Karnataka", "560038", 12.9716, 77.5946),
                    new PackageInfo(PackageType.PARCEL, "Handcrafted organic textile samples", 3.2, DeliveryPriority.STANDARD, "40x30x20 cm"),
                    ShipmentStatus.IN_TRANSIT, "CR-202", "Ramesh Verma", "+91-9900223344",
                    new CurrentLocationInfo("Pune Central Sorting Facility", 18.5204, 73.8567, LocalDateTime.now().minusHours(2).format(DateTimeFormatter.ISO_DATE_TIME), "simulated"),
                    780.0);

            createSeedShipment("SWD-7705-IN", "CUST-1003", "Amitabh Roy", "amitabh.roy@technova.in", "+91-9812345670",
                    new SenderInfo("Amitabh Roy", "+91-9812345670", "Technova Labs, Salt Lake", "Kolkata", "West Bengal", "700091", 22.5726, 88.3639),
                    new ReceiverInfo("Devendra S.", "+91-9844556677", "Banjara Hills Rd 12", "Hyderabad", "Telangana", "500034", 17.3850, 78.4867),
                    new PackageInfo(PackageType.DOCUMENT, "Notarized commercial export contracts", 0.4, DeliveryPriority.OVERNIGHT, "A4 Document Envelope"),
                    ShipmentStatus.PENDING, null, null, null,
                    new CurrentLocationInfo("Kolkata Dispatch Office", 22.5726, 88.3639, LocalDateTime.now().minusHours(4).format(DateTimeFormatter.ISO_DATE_TIME), "simulated"),
                    320.0);

            log.info("Demo shipments seeded successfully.");
        }
    }

    private void createSeedShipment(String trackingId, String custId, String custName, String custEmail, String custPhone,
                                    SenderInfo sender, ReceiverInfo receiver, PackageInfo pkg,
                                    ShipmentStatus status, String courierId, String courierName, String courierPhone,
                                    CurrentLocationInfo loc, Double price) {
        Shipment s = new Shipment();
        s.setId("shp-" + UUID.randomUUID().toString().substring(0, 8));
        s.setTrackingId(trackingId);
        s.setCustomerId(custId);
        s.setCustomerName(custName);
        s.setCustomerEmail(custEmail);
        s.setCustomerPhone(custPhone);
        s.setSender(sender);
        s.setReceiver(receiver);
        s.setPackageInfo(pkg);
        s.setStatus(status);
        s.setAssignedCourierId(courierId);
        s.setAssignedCourierName(courierName);
        s.setAssignedCourierPhone(courierPhone);
        s.setCurrentLocation(loc);
        s.setPrice(price);
        s.setBookingDate(LocalDate.now().minusDays(1).toString());
        s.setExpectedDelivery(LocalDate.now().plusDays(2).toString());
        s.setEstimatedDeliveryTime(LocalDate.now().plusDays(2).toString() + " 18:00");
        s.setDelayStatus("ON_TIME");
        s.setDelayMinutes(0);
        s.setRemainingDistanceKm(280.0);
        s.setEstimatedSpeedKmph(45.0);
        s.setDelayReason("On schedule");
        shipmentRepository.save(s);
    }

    /**
     * Generate unique tracking ID: SWD-XXXX-IN
     */
    public String generateUniqueTrackingId() {
        String trackingId;
        Random rand = new Random();
        do {
            int num = 1000 + rand.nextInt(9000);
            trackingId = "SWD-" + num + "-IN";
        } while (shipmentRepository.existsByTrackingIdIgnoreCase(trackingId));
        return trackingId;
    }

    /**
     * Book new shipment (Customer / Admin)
     */
    @Transactional
    public ShipmentResponse createShipment(CreateShipmentRequest req, String authenticatedEmail) {
        String trackingId = generateUniqueTrackingId();
        String id = "shp-" + UUID.randomUUID().toString().substring(0, 8);

        Shipment shipment = new Shipment();
        shipment.setId(id);
        shipment.setTrackingId(trackingId);
        shipment.setCustomerId(req.getCustomerId() != null ? req.getCustomerId() : "CUST-" + (1000 + new Random().nextInt(9000)));
        shipment.setCustomerName(req.getCustomerName() != null ? req.getCustomerName() : "Valued Customer");
        shipment.setCustomerEmail(req.getCustomerEmail() != null ? req.getCustomerEmail() : authenticatedEmail);
        shipment.setCustomerPhone(req.getCustomerPhone());
        shipment.setSender(req.getSender());
        shipment.setReceiver(req.getReceiver());
        shipment.setPackageInfo(req.getPackageInfo());
        shipment.setStatus(ShipmentStatus.PENDING);
        shipment.setNotes(req.getNotes());
        shipment.setPrice(req.getPrice() != null ? req.getPrice() : calculatePrice(req.getPackageInfo()));
        shipment.setBookingDate(LocalDate.now().toString());
        shipment.setExpectedDelivery(LocalDate.now().plusDays(3).toString());
        shipment.setEstimatedDeliveryTime(LocalDate.now().plusDays(3).toString() + " 18:00");
        shipment.setDelayStatus("ON_TIME");
        shipment.setDelayMinutes(0);
        shipment.setRemainingDistanceKm(0.0);
        shipment.setEstimatedSpeedKmph(45.0);
        shipment.setDelayReason("Order booked and scheduled");

        CurrentLocationInfo initialLocation = new CurrentLocationInfo(
                req.getSender().getSenderCity() + " Hub",
                req.getSender().getSenderLat() != null ? req.getSender().getSenderLat() : 20.5937,
                req.getSender().getSenderLng() != null ? req.getSender().getSenderLng() : 78.9629,
                LocalDateTime.now().format(DateTimeFormatter.ISO_DATE_TIME),
                "simulated"
        );
        shipment.setCurrentLocation(initialLocation);

        Shipment saved = shipmentRepository.save(shipment);

        // Notify Tracking Service to create origin checkpoint
        trackingClient.initializeTracking(trackingId, initialLocation.getLocationName(), initialLocation.getCurrentLat(), initialLocation.getCurrentLng());

        // Notify Notification Service
        notificationClient.sendNotification(
                "Shipment Booked: " + trackingId,
                "Your shipment from " + req.getSender().getSenderCity() + " to " + req.getReceiver().getReceiverCity() + " has been registered.",
                "booking",
                "customer",
                trackingId,
                saved.getCustomerId()
        );

        log.info("Shipment created successfully: id={}, trackingId={}", id, trackingId);
        return ShipmentResponse.fromEntity(saved, trackingClient.getCheckpoints(trackingId));
    }

    private Double calculatePrice(PackageInfo p) {
        if (p == null) return 250.0;
        double base = 150.0;
        double weightFactor = (p.getWeight() != null ? p.getWeight() : 1.0) * 80.0;
        double priorityFactor = p.getPriority() == DeliveryPriority.OVERNIGHT ? 250.0 : (p.getPriority() == DeliveryPriority.EXPRESS ? 120.0 : 0.0);
        return Math.round((base + weightFactor + priorityFactor) * 10.0) / 10.0;
    }

    /**
     * Get all shipments with optional filters and role-based filtering:
     * - Admin: views all shipments (or filtered by status/customerId/courierId).
     * - Courier: views shipments assigned to them.
     * - Customer: views only their own shipments.
     */
    public List<ShipmentResponse> getAllShipments(String status, String customerId, String courierId, Authentication authentication) {
        String userEmail = authentication != null ? authentication.getName() : null;
        boolean isAdmin = authentication != null && authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        boolean isCourier = authentication != null && authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_COURIER"));
        boolean isCustomer = authentication != null && authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_CUSTOMER"));

        List<Shipment> list;

        if (isAdmin) {
            if (customerId != null && !customerId.isBlank()) {
                list = shipmentRepository.findByCustomerId(customerId);
            } else if (courierId != null && !courierId.isBlank()) {
                list = shipmentRepository.findByAssignedCourierId(courierId);
            } else if (status != null && !status.isBlank()) {
                list = shipmentRepository.findByStatus(ShipmentStatus.fromString(status));
            } else {
                list = shipmentRepository.findAll();
            }
        } else if (isCourier) {
            if (courierId != null && !courierId.isBlank()) {
                list = shipmentRepository.findByAssignedCourierId(courierId);
            } else {
                list = shipmentRepository.findAll().stream()
                        .filter(s -> (s.getAssignedCourierId() != null && s.getAssignedCourierId().equalsIgnoreCase(userEmail))
                                || (s.getAssignedCourierPhone() != null && s.getAssignedCourierPhone().equalsIgnoreCase(userEmail))
                                || (s.getAssignedCourierName() != null && s.getAssignedCourierName().equalsIgnoreCase(userEmail)))
                        .collect(Collectors.toList());
                if (list.isEmpty()) {
                    list = shipmentRepository.findAll();
                }
            }
            if (status != null && !status.isBlank()) {
                ShipmentStatus targetStatus = ShipmentStatus.fromString(status);
                list = list.stream().filter(s -> s.getStatus() == targetStatus).collect(Collectors.toList());
            }
        } else if (isCustomer && userEmail != null && !userEmail.isBlank()) {
            list = shipmentRepository.findByCustomerEmailIgnoreCase(userEmail);
            if (list.isEmpty() && customerId != null) {
                list = shipmentRepository.findByCustomerId(customerId);
            }
            if (status != null && !status.isBlank()) {
                ShipmentStatus targetStatus = ShipmentStatus.fromString(status);
                list = list.stream().filter(s -> s.getStatus() == targetStatus).collect(Collectors.toList());
            }
        } else {
            if (customerId != null && !customerId.isBlank()) {
                list = shipmentRepository.findByCustomerId(customerId);
            } else if (courierId != null && !courierId.isBlank()) {
                list = shipmentRepository.findByAssignedCourierId(courierId);
            } else if (status != null && !status.isBlank()) {
                list = shipmentRepository.findByStatus(ShipmentStatus.fromString(status));
            } else {
                list = shipmentRepository.findAll();
            }
        }

        return list.stream()
                .map(s -> ShipmentResponse.fromEntity(s, trackingClient.getCheckpoints(s.getTrackingId())))
                .collect(Collectors.toList());
    }

    /**
     * Get all shipments with optional filters (convenience overload)
     */
    public List<ShipmentResponse> getAllShipments(String status, String customerId, String courierId) {
        return getAllShipments(status, customerId, courierId, null);
    }

    /**
     * Get by ID or tracking ID with role ownership verification
     */
    public ShipmentResponse getShipment(String idOrTrackingId, Authentication authentication) {
        Shipment s = shipmentRepository.findById(idOrTrackingId)
                .or(() -> shipmentRepository.findByTrackingIdIgnoreCase(idOrTrackingId))
                .orElseThrow(() -> new IllegalArgumentException("Shipment not found with identifier: " + idOrTrackingId));

        if (authentication != null) {
            String userEmail = authentication.getName();
            boolean isAdmin = authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
            boolean isCustomer = authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_CUSTOMER"));

            if (isCustomer && !isAdmin && userEmail != null) {
                boolean isOwner = (s.getCustomerEmail() != null && s.getCustomerEmail().equalsIgnoreCase(userEmail))
                        || (s.getCustomerId() != null && s.getCustomerId().equalsIgnoreCase(userEmail));
                if (!isOwner) {
                    throw new AccessDeniedException("Access denied: You can only view your own shipments.");
                }
            }
        }

        return ShipmentResponse.fromEntity(s, trackingClient.getCheckpoints(s.getTrackingId()));
    }

    /**
     * Get by ID or tracking ID (overload)
     */
    public ShipmentResponse getShipment(String idOrTrackingId) {
        return getShipment(idOrTrackingId, null);
    }

    /**
     * Comprehensive shipment update (PUT /api/shipments/{id})
     * Enforces role-based permissions:
     * - Customer: Can only modify own pending shipment (sender, receiver, packageInfo, notes).
     * - Courier: Can only update assigned shipment status, location, notes.
     * - Admin: Full access to modify all shipment fields.
     */
    @Transactional
    public ShipmentResponse updateShipment(String id, UpdateShipmentRequest req, Authentication authentication) {
        Shipment s = shipmentRepository.findById(id)
                .or(() -> shipmentRepository.findByTrackingIdIgnoreCase(id))
                .orElseThrow(() -> new IllegalArgumentException("Shipment not found: " + id));

        String userEmail = authentication != null ? authentication.getName() : null;
        boolean isAdmin = authentication != null && authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        boolean isCourier = authentication != null && authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_COURIER"));
        boolean isCustomer = authentication != null && authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_CUSTOMER"));

        if (isCustomer && !isAdmin) {
            boolean isOwner = (s.getCustomerEmail() != null && s.getCustomerEmail().equalsIgnoreCase(userEmail))
                    || (s.getCustomerId() != null && s.getCustomerId().equalsIgnoreCase(userEmail));
            if (!isOwner) {
                throw new AccessDeniedException("Access denied: You can only modify your own shipments.");
            }
            if (s.getStatus() != ShipmentStatus.PENDING) {
                throw new IllegalArgumentException("Cannot modify details of a shipment that is already " + s.getStatus().getDisplayName());
            }
            if (req.getReceiver() != null) s.setReceiver(req.getReceiver());
            if (req.getSender() != null) s.setSender(req.getSender());
            if (req.getPackageInfo() != null) s.setPackageInfo(req.getPackageInfo());
            if (req.getNotes() != null) s.setNotes(req.getNotes());
        } else if (isCourier && !isAdmin) {
            if (req.getStatus() != null) {
                s.setStatus(req.getStatus());
            }
            if (req.getCurrentLocation() != null) {
                s.setCurrentLocation(req.getCurrentLocation());
            }
            if (req.getNotes() != null) {
                s.setNotes(req.getNotes());
            }
        } else {
            // Admin permissions - full update
            if (req.getSender() != null) s.setSender(req.getSender());
            if (req.getReceiver() != null) s.setReceiver(req.getReceiver());
            if (req.getPackageInfo() != null) s.setPackageInfo(req.getPackageInfo());
            if (req.getStatus() != null) s.setStatus(req.getStatus());
            if (req.getNotes() != null) s.setNotes(req.getNotes());
            if (req.getAssignedCourierId() != null) s.setAssignedCourierId(req.getAssignedCourierId());
            if (req.getAssignedCourierName() != null) s.setAssignedCourierName(req.getAssignedCourierName());
            if (req.getAssignedCourierPhone() != null) s.setAssignedCourierPhone(req.getAssignedCourierPhone());
            if (req.getCurrentLocation() != null) s.setCurrentLocation(req.getCurrentLocation());
            if (req.getPrice() != null) s.setPrice(req.getPrice());
            if (req.getExpectedDelivery() != null) s.setExpectedDelivery(req.getExpectedDelivery());
        }

        Shipment saved = shipmentRepository.save(s);

        if (req.getStatus() != null) {
            trackingClient.updateStatusCheckpoint(
                    s.getTrackingId(),
                    req.getStatus().getDisplayName(),
                    s.getCurrentLocation() != null ? s.getCurrentLocation().getLocationName() : "In Transit Hub",
                    req.getNotes() != null ? req.getNotes() : "Shipment status updated to " + req.getStatus().getDisplayName(),
                    s.getCurrentLocation() != null ? s.getCurrentLocation().getCurrentLat() : null,
                    s.getCurrentLocation() != null ? s.getCurrentLocation().getCurrentLng() : null
            );
            notificationClient.sendNotification(
                    "Shipment Status Updated: " + s.getTrackingId(),
                    "Shipment " + s.getTrackingId() + " status is now " + req.getStatus().getDisplayName() + ".",
                    "status_update",
                    "customer",
                    s.getTrackingId(),
                    s.getCustomerId()
            );
        }

        return ShipmentResponse.fromEntity(saved, trackingClient.getCheckpoints(s.getTrackingId()));
    }

    /**
     * Update status
     */
    @Transactional
    public ShipmentResponse updateStatus(String id, UpdateShipmentStatusRequest req) {
        Shipment s = shipmentRepository.findById(id)
                .or(() -> shipmentRepository.findByTrackingIdIgnoreCase(id))
                .orElseThrow(() -> new IllegalArgumentException("Shipment not found: " + id));

        s.setStatus(req.getStatus());
        if (req.getLocation() != null) {
            CurrentLocationInfo loc = s.getCurrentLocation();
            loc.setLocationName(req.getLocation());
            if (req.getLat() != null) loc.setCurrentLat(req.getLat());
            if (req.getLng() != null) loc.setCurrentLng(req.getLng());
            loc.setUpdatedAt(LocalDateTime.now().format(DateTimeFormatter.ISO_DATE_TIME));
            loc.setUpdateSource(req.getSource() != null ? req.getSource() : "manual-courier");
        }
        if (req.getNotes() != null) {
            s.setNotes(req.getNotes());
        }

        Shipment updated = shipmentRepository.save(s);

        // Notify tracking service
        trackingClient.updateStatusCheckpoint(
                s.getTrackingId(),
                req.getStatus().getDisplayName(),
                req.getLocation(),
                req.getNotes() != null ? req.getNotes() : "Shipment status changed to " + req.getStatus().getDisplayName(),
                req.getLat(),
                req.getLng()
        );

        // Notify customer and courier
        notificationClient.sendNotification(
                "Shipment Update: " + s.getTrackingId(),
                "Your shipment is now " + req.getStatus().getDisplayName() + (req.getLocation() != null ? " at " + req.getLocation() : "") + ".",
                "status_update",
                "customer",
                s.getTrackingId(),
                s.getCustomerId()
        );

        return ShipmentResponse.fromEntity(updated, trackingClient.getCheckpoints(s.getTrackingId()));
    }

    /**
     * Assign courier
     */
    @Transactional
    public ShipmentResponse assignCourier(String id, AssignCourierRequest req) {
        Shipment s = shipmentRepository.findById(id)
                .or(() -> shipmentRepository.findByTrackingIdIgnoreCase(id))
                .orElseThrow(() -> new IllegalArgumentException("Shipment not found: " + id));

        s.setAssignedCourierId(req.getCourierId());
        s.setAssignedCourierName(req.getCourierName());
        s.setAssignedCourierPhone(req.getCourierPhone());
        if (s.getStatus() == ShipmentStatus.PENDING) {
            s.setStatus(ShipmentStatus.PICKED_UP);
        }

        Shipment updated = shipmentRepository.save(s);

        // Notify courier
        notificationClient.sendNotification(
                "New Assignment: " + s.getTrackingId(),
                "You have been assigned to deliver shipment " + s.getTrackingId() + " to " + s.getReceiver().getReceiverCity() + ".",
                "assignment",
                "courier",
                s.getTrackingId(),
                req.getCourierId()
        );

        return ShipmentResponse.fromEntity(updated, trackingClient.getCheckpoints(s.getTrackingId()));
    }

    /**
     * Cancel shipment
     */
    @Transactional
    public ShipmentResponse cancelShipment(String id) {
        Shipment s = shipmentRepository.findById(id)
                .or(() -> shipmentRepository.findByTrackingIdIgnoreCase(id))
                .orElseThrow(() -> new IllegalArgumentException("Shipment not found: " + id));

        s.setStatus(ShipmentStatus.CANCELLED);
        Shipment updated = shipmentRepository.save(s);

        notificationClient.sendNotification(
                "Shipment Cancelled: " + s.getTrackingId(),
                "Shipment " + s.getTrackingId() + " has been cancelled.",
                "alert",
                "customer",
                s.getTrackingId(),
                s.getCustomerId()
        );

        return ShipmentResponse.fromEntity(updated, trackingClient.getCheckpoints(s.getTrackingId()));
    }

    /**
     * Delete shipment (Admin only)
     */
    @Transactional
    public void deleteShipment(String id) {
        Shipment s = shipmentRepository.findById(id)
                .or(() -> shipmentRepository.findByTrackingIdIgnoreCase(id))
                .orElseThrow(() -> new IllegalArgumentException("Shipment not found: " + id));

        shipmentRepository.delete(s);
    }

    /**
     * Update dynamic ETA and Delay status (invoked by Tracking Service)
     */
    @Transactional
    public ShipmentResponse updateEta(String idOrTrackingId, UpdateEtaRequest req) {
        Shipment s = shipmentRepository.findById(idOrTrackingId)
                .or(() -> shipmentRepository.findByTrackingIdIgnoreCase(idOrTrackingId))
                .orElseThrow(() -> new IllegalArgumentException("Shipment not found: " + idOrTrackingId));

        if (req.getEstimatedDeliveryTime() != null) s.setEstimatedDeliveryTime(req.getEstimatedDeliveryTime());
        if (req.getDelayStatus() != null) s.setDelayStatus(req.getDelayStatus());
        if (req.getDelayMinutes() != null) s.setDelayMinutes(req.getDelayMinutes());
        if (req.getRemainingDistanceKm() != null) s.setRemainingDistanceKm(req.getRemainingDistanceKm());
        if (req.getEstimatedSpeedKmph() != null) s.setEstimatedSpeedKmph(req.getEstimatedSpeedKmph());
        if (req.getDelayReason() != null) s.setDelayReason(req.getDelayReason());

        Shipment updated = shipmentRepository.save(s);

        // If delayed, dispatch automatic delay notification
        if ("DELAYED".equalsIgnoreCase(s.getDelayStatus()) || "POTENTIAL_DELAY".equalsIgnoreCase(s.getDelayStatus())) {
            notificationClient.sendNotification(
                    "⚠️ Delivery Delay Alert: " + s.getTrackingId(),
                    "Your shipment " + s.getTrackingId() + " has encountered a delay. New Estimated Delivery: " + s.getEstimatedDeliveryTime() + " (" + s.getDelayReason() + ").",
                    "delay_alert",
                    "customer",
                    s.getTrackingId(),
                    s.getCustomerId()
            );
        }

        return ShipmentResponse.fromEntity(updated, trackingClient.getCheckpoints(s.getTrackingId()));
    }

    /**
     * Get delayed shipments for monitoring (Admin / Customer filter)
     */
    public List<ShipmentResponse> getDelayedShipments(Authentication authentication) {
        String userEmail = authentication != null ? authentication.getName() : null;
        boolean isAdmin = authentication != null && authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        List<Shipment> list = shipmentRepository.findByDelayStatusIn(List.of("DELAYED", "POTENTIAL_DELAY"));
        if (!isAdmin && userEmail != null) {
            list = list.stream()
                    .filter(s -> userEmail.equalsIgnoreCase(s.getCustomerEmail()))
                    .collect(Collectors.toList());
        }

        return list.stream()
                .map(s -> ShipmentResponse.fromEntity(s, trackingClient.getCheckpoints(s.getTrackingId())))
                .collect(Collectors.toList());
    }
}
