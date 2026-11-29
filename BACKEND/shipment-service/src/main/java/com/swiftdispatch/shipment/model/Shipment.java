package com.swiftdispatch.shipment.model;

import jakarta.persistence.*;

@Entity
@Table(name = "shipments", indexes = {
    @Index(name = "idx_shipment_tracking_id", columnList = "trackingId", unique = true),
    @Index(name = "idx_shipment_customer_id", columnList = "customerId"),
    @Index(name = "idx_shipment_courier_id", columnList = "assignedCourierId")
})
public class Shipment {

    @Id
    @Column(length = 64, nullable = false)
    private String id;

    @Column(nullable = false, unique = true, length = 32)
    private String trackingId;

    @Column(nullable = false, length = 64)
    private String customerId;

    @Column(nullable = false, length = 100)
    private String customerName;

    @Column(length = 150)
    private String customerEmail;

    @Column(length = 30)
    private String customerPhone;

    @Embedded
    private SenderInfo sender = new SenderInfo();

    @Embedded
    private ReceiverInfo receiver = new ReceiverInfo();

    @Embedded
    private PackageInfo packageInfo = new PackageInfo();

    @Column(nullable = false, length = 50)
    private String bookingDate;

    @Column(length = 50)
    private String expectedDelivery;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ShipmentStatus status = ShipmentStatus.PENDING;

    @Column(length = 64)
    private String assignedCourierId;

    @Column(length = 100)
    private String assignedCourierName;

    @Column(length = 30)
    private String assignedCourierPhone;

    @Embedded
    private CurrentLocationInfo currentLocation = new CurrentLocationInfo();

    @Column(length = 500)
    private String notes;

    @Column(nullable = false)
    private Double price = 0.0;

    @Column(length = 60)
    private String estimatedDeliveryTime;

    @Column(length = 30)
    private String delayStatus = "ON_TIME";

    @Column
    private Integer delayMinutes = 0;

    @Column
    private Double remainingDistanceKm = 0.0;

    @Column
    private Double estimatedSpeedKmph = 45.0;

    @Column(length = 255)
    private String delayReason = "On schedule";

    public Shipment() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTrackingId() { return trackingId; }
    public void setTrackingId(String trackingId) { this.trackingId = trackingId; }

    public String getCustomerId() { return customerId; }
    public void setCustomerId(String customerId) { this.customerId = customerId; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getCustomerEmail() { return customerEmail; }
    public void setCustomerEmail(String customerEmail) { this.customerEmail = customerEmail; }

    public String getCustomerPhone() { return customerPhone; }
    public void setCustomerPhone(String customerPhone) { this.customerPhone = customerPhone; }

    public SenderInfo getSender() { return sender; }
    public void setSender(SenderInfo sender) { this.sender = sender; }

    public ReceiverInfo getReceiver() { return receiver; }
    public void setReceiver(ReceiverInfo receiver) { this.receiver = receiver; }

    public PackageInfo getPackageInfo() { return packageInfo; }
    public void setPackageInfo(PackageInfo packageInfo) { this.packageInfo = packageInfo; }

    public String getBookingDate() { return bookingDate; }
    public void setBookingDate(String bookingDate) { this.bookingDate = bookingDate; }

    public String getExpectedDelivery() { return expectedDelivery; }
    public void setExpectedDelivery(String expectedDelivery) { this.expectedDelivery = expectedDelivery; }

    public ShipmentStatus getStatus() { return status; }
    public void setStatus(ShipmentStatus status) { this.status = status; }

    public String getAssignedCourierId() { return assignedCourierId; }
    public void setAssignedCourierId(String assignedCourierId) { this.assignedCourierId = assignedCourierId; }

    public String getAssignedCourierName() { return assignedCourierName; }
    public void setAssignedCourierName(String assignedCourierName) { this.assignedCourierName = assignedCourierName; }

    public String getAssignedCourierPhone() { return assignedCourierPhone; }
    public void setAssignedCourierPhone(String assignedCourierPhone) { this.assignedCourierPhone = assignedCourierPhone; }

    public CurrentLocationInfo getCurrentLocation() { return currentLocation; }
    public void setCurrentLocation(CurrentLocationInfo currentLocation) { this.currentLocation = currentLocation; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }

    public String getEstimatedDeliveryTime() { return estimatedDeliveryTime; }
    public void setEstimatedDeliveryTime(String estimatedDeliveryTime) { this.estimatedDeliveryTime = estimatedDeliveryTime; }

    public String getDelayStatus() { return delayStatus; }
    public void setDelayStatus(String delayStatus) { this.delayStatus = delayStatus; }

    public Integer getDelayMinutes() { return delayMinutes; }
    public void setDelayMinutes(Integer delayMinutes) { this.delayMinutes = delayMinutes; }

    public Double getRemainingDistanceKm() { return remainingDistanceKm; }
    public void setRemainingDistanceKm(Double remainingDistanceKm) { this.remainingDistanceKm = remainingDistanceKm; }

    public Double getEstimatedSpeedKmph() { return estimatedSpeedKmph; }
    public void setEstimatedSpeedKmph(Double estimatedSpeedKmph) { this.estimatedSpeedKmph = estimatedSpeedKmph; }

    public String getDelayReason() { return delayReason; }
    public void setDelayReason(String delayReason) { this.delayReason = delayReason; }
}
