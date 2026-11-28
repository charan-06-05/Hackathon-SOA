package com.swiftdispatch.shipment.dto;

import com.swiftdispatch.shipment.model.*;

public class UpdateShipmentRequest {

    private SenderInfo sender;
    private ReceiverInfo receiver;
    private PackageInfo packageInfo;
    private ShipmentStatus status;
    private String notes;
    private String assignedCourierId;
    private String assignedCourierName;
    private String assignedCourierPhone;
    private CurrentLocationInfo currentLocation;
    private Double price;
    private String expectedDelivery;

    public UpdateShipmentRequest() {}

    public SenderInfo getSender() { return sender; }
    public void setSender(SenderInfo sender) { this.sender = sender; }

    public ReceiverInfo getReceiver() { return receiver; }
    public void setReceiver(ReceiverInfo receiver) { this.receiver = receiver; }

    public PackageInfo getPackageInfo() { return packageInfo; }
    public void setPackageInfo(PackageInfo packageInfo) { this.packageInfo = packageInfo; }

    public ShipmentStatus getStatus() { return status; }
    public void setStatus(ShipmentStatus status) { this.status = status; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public String getAssignedCourierId() { return assignedCourierId; }
    public void setAssignedCourierId(String assignedCourierId) { this.assignedCourierId = assignedCourierId; }

    public String getAssignedCourierName() { return assignedCourierName; }
    public void setAssignedCourierName(String assignedCourierName) { this.assignedCourierName = assignedCourierName; }

    public String getAssignedCourierPhone() { return assignedCourierPhone; }
    public void setAssignedCourierPhone(String assignedCourierPhone) { this.assignedCourierPhone = assignedCourierPhone; }

    public CurrentLocationInfo getCurrentLocation() { return currentLocation; }
    public void setCurrentLocation(CurrentLocationInfo currentLocation) { this.currentLocation = currentLocation; }

    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }

    public String getExpectedDelivery() { return expectedDelivery; }
    public void setExpectedDelivery(String expectedDelivery) { this.expectedDelivery = expectedDelivery; }
}
