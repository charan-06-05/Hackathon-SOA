package com.swiftdispatch.shipment.model;

public enum PackageType {
    DOCUMENT("Document"),
    PARCEL("Parcel"),
    FRAGILE("Fragile"),
    ELECTRONICS("Electronics"),
    HEAVY_CARGO("Heavy Cargo");

    private final String displayName;

    PackageType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @com.fasterxml.jackson.annotation.JsonCreator
    public static PackageType fromString(String text) {
        if (text == null) return PARCEL;
        for (PackageType t : PackageType.values()) {
            if (t.name().equalsIgnoreCase(text) || t.displayName.equalsIgnoreCase(text)) {
                return t;
            }
        }
        return PARCEL;
    }
}
