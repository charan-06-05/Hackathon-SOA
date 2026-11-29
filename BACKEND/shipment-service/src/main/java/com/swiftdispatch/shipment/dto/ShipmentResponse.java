package com.swiftdispatch.shipment.dto;

import com.swiftdispatch.shipment.model.Shipment;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ShipmentResponse {
    private String id;
    private String trackingId;
    private String customerId;
    private String customerName;
    private String customerEmail;
    private String customerPhone;
    private Map<String, Object> sender;
    private Map<String, Object> receiver;
    private Map<String, Object> packageDetails;
    private String bookingDate;
    private String expectedDelivery;
    private String guaranteedDeliveryDate;
    private String estimatedDeliveryTime;
    private String delayStatus = "ON_TIME";
    private Integer delayMinutes = 0;
    private Double remainingDistanceKm = 0.0;
    private Double estimatedSpeedKmph = 45.0;
    private String delayReason = "On schedule";
    private boolean isDelayed = false;
    private String status;
    private String assignedCourierId;
    private String assignedCourierName;
    private String assignedCourierPhone;
    private Map<String, Object> currentLocation;
    private List<TrackingCheckpointDto> timeline = new ArrayList<>();
    private String notes;
    private Double price;

    public ShipmentResponse() {}

    public static ShipmentResponse fromEntity(Shipment s, List<TrackingCheckpointDto> checkpoints) {
        ShipmentResponse res = new ShipmentResponse();
        res.id = s.getId();
        res.trackingId = s.getTrackingId();
        res.customerId = s.getCustomerId();
        res.customerName = s.getCustomerName();
        res.customerEmail = s.getCustomerEmail();
        res.customerPhone = s.getCustomerPhone();

        if (s.getSender() != null) {
            res.sender = Map.of(
                    "name", s.getSender().getSenderName() != null ? s.getSender().getSenderName() : "",
                    "phone", s.getSender().getSenderPhone() != null ? s.getSender().getSenderPhone() : "",
                    "address", s.getSender().getSenderAddress() != null ? s.getSender().getSenderAddress() : "",
                    "city", s.getSender().getSenderCity() != null ? s.getSender().getSenderCity() : "",
                    "state", s.getSender().getSenderState() != null ? s.getSender().getSenderState() : "",
                    "pincode", s.getSender().getSenderPincode() != null ? s.getSender().getSenderPincode() : "",
                    "lat", s.getSender().getSenderLat() != null ? s.getSender().getSenderLat() : 0.0,
                    "lng", s.getSender().getSenderLng() != null ? s.getSender().getSenderLng() : 0.0
            );
        }

        if (s.getReceiver() != null) {
            res.receiver = Map.of(
                    "name", s.getReceiver().getReceiverName() != null ? s.getReceiver().getReceiverName() : "",
                    "phone", s.getReceiver().getReceiverPhone() != null ? s.getReceiver().getReceiverPhone() : "",
                    "address", s.getReceiver().getReceiverAddress() != null ? s.getReceiver().getReceiverAddress() : "",
                    "city", s.getReceiver().getReceiverCity() != null ? s.getReceiver().getReceiverCity() : "",
                    "state", s.getReceiver().getReceiverState() != null ? s.getReceiver().getReceiverState() : "",
                    "pincode", s.getReceiver().getReceiverPincode() != null ? s.getReceiver().getReceiverPincode() : "",
                    "lat", s.getReceiver().getReceiverLat() != null ? s.getReceiver().getReceiverLat() : 0.0,
                    "lng", s.getReceiver().getReceiverLng() != null ? s.getReceiver().getReceiverLng() : 0.0
            );
        }

        if (s.getPackageInfo() != null) {
            res.packageDetails = Map.of(
                    "type", s.getPackageInfo().getPackageType() != null ? s.getPackageInfo().getPackageType().getDisplayName() : "Parcel",
                    "description", s.getPackageInfo().getDescription() != null ? s.getPackageInfo().getDescription() : "",
                    "weight", s.getPackageInfo().getWeight() != null ? s.getPackageInfo().getWeight() : 1.0,
                    "priority", s.getPackageInfo().getPriority() != null ? s.getPackageInfo().getPriority().getDisplayName() : "Standard",
                    "dimensions", s.getPackageInfo().getDimensions() != null ? s.getPackageInfo().getDimensions() : ""
            );
        }

        res.bookingDate = s.getBookingDate();
        res.expectedDelivery = s.getExpectedDelivery();
        res.guaranteedDeliveryDate = s.getExpectedDelivery();
        res.estimatedDeliveryTime = s.getEstimatedDeliveryTime() != null ? s.getEstimatedDeliveryTime() : s.getExpectedDelivery();
        res.delayStatus = s.getDelayStatus() != null ? s.getDelayStatus() : "ON_TIME";
        res.delayMinutes = s.getDelayMinutes() != null ? s.getDelayMinutes() : 0;
        res.remainingDistanceKm = s.getRemainingDistanceKm() != null ? s.getRemainingDistanceKm() : 0.0;
        res.estimatedSpeedKmph = s.getEstimatedSpeedKmph() != null ? s.getEstimatedSpeedKmph() : 45.0;
        res.delayReason = s.getDelayReason() != null ? s.getDelayReason() : "On schedule";
        res.isDelayed = "DELAYED".equalsIgnoreCase(res.delayStatus) || "POTENTIAL_DELAY".equalsIgnoreCase(res.delayStatus);
        res.status = s.getStatus() != null ? s.getStatus().getDisplayName() : "Pending";
        res.assignedCourierId = s.getAssignedCourierId();
        res.assignedCourierName = s.getAssignedCourierName();
        res.assignedCourierPhone = s.getAssignedCourierPhone();

        if (s.getCurrentLocation() != null) {
            res.currentLocation = Map.of(
                    "name", s.getCurrentLocation().getLocationName() != null ? s.getCurrentLocation().getLocationName() : "",
                    "lat", s.getCurrentLocation().getCurrentLat() != null ? s.getCurrentLocation().getCurrentLat() : 0.0,
                    "lng", s.getCurrentLocation().getCurrentLng() != null ? s.getCurrentLocation().getCurrentLng() : 0.0,
                    "updatedAt", s.getCurrentLocation().getUpdatedAt() != null ? s.getCurrentLocation().getUpdatedAt() : "",
                    "updateSource", s.getCurrentLocation().getUpdateSource() != null ? s.getCurrentLocation().getUpdateSource() : "simulated"
            );
        }

        res.timeline = checkpoints != null ? checkpoints : new ArrayList<>();
        res.notes = s.getNotes();
        res.price = s.getPrice();

        return res;
    }

    public String getId() { return id; }
    public String getTrackingId() { return trackingId; }
    public String getCustomerId() { return customerId; }
    public String getCustomerName() { return customerName; }
    public String getCustomerEmail() { return customerEmail; }
    public String getCustomerPhone() { return customerPhone; }
    public Map<String, Object> getSender() { return sender; }
    public Map<String, Object> getReceiver() { return receiver; }
    public Map<String, Object> getPackage() { return packageDetails; }
    public String getBookingDate() { return bookingDate; }
    public String getExpectedDelivery() { return expectedDelivery; }
    public String getGuaranteedDeliveryDate() { return guaranteedDeliveryDate; }
    public String getEstimatedDeliveryTime() { return estimatedDeliveryTime; }
    public String getDelayStatus() { return delayStatus; }
    public Integer getDelayMinutes() { return delayMinutes; }
    public Double getRemainingDistanceKm() { return remainingDistanceKm; }
    public Double getEstimatedSpeedKmph() { return estimatedSpeedKmph; }
    public String getDelayReason() { return delayReason; }
    public boolean isDelayed() { return isDelayed; }
    public String getStatus() { return status; }
    public String getAssignedCourierId() { return assignedCourierId; }
    public String getAssignedCourierName() { return assignedCourierName; }
    public String getAssignedCourierPhone() { return assignedCourierPhone; }
    public Map<String, Object> getCurrentLocation() { return currentLocation; }
    public List<TrackingCheckpointDto> getTimeline() { return timeline; }
    public String getNotes() { return notes; }
    public Double getPrice() { return price; }
}
