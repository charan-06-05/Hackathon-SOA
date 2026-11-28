package com.swiftdispatch.shipment.model;

public enum DeliveryPriority {
    STANDARD("Standard"),
    EXPRESS("Express"),
    OVERNIGHT("Overnight");

    private final String displayName;

    DeliveryPriority(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @com.fasterxml.jackson.annotation.JsonCreator
    public static DeliveryPriority fromString(String text) {
        if (text == null) return STANDARD;
        for (DeliveryPriority p : DeliveryPriority.values()) {
            if (p.name().equalsIgnoreCase(text) || p.displayName.equalsIgnoreCase(text)) {
                return p;
            }
        }
        return STANDARD;
    }
}
