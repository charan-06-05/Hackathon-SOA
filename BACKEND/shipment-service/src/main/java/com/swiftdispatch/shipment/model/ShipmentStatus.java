package com.swiftdispatch.shipment.model;

public enum ShipmentStatus {
    PENDING("Pending"),
    PICKED_UP("Picked Up"),
    IN_TRANSIT("In Transit"),
    OUT_FOR_DELIVERY("Out for Delivery"),
    DELIVERED("Delivered"),
    CANCELLED("Cancelled");

    private final String displayName;

    ShipmentStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @com.fasterxml.jackson.annotation.JsonCreator
    public static ShipmentStatus fromString(String text) {
        if (text == null) return PENDING;
        if ("booked".equalsIgnoreCase(text.trim())) {
            return PENDING;
        }
        for (ShipmentStatus s : ShipmentStatus.values()) {
            if (s.name().equalsIgnoreCase(text) || s.displayName.equalsIgnoreCase(text) ||
                s.name().replace("_", " ").equalsIgnoreCase(text.trim())) {
                return s;
            }
        }
        return PENDING;
    }
}
