package com.swiftdispatch.shipment.model;

import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

@Embeddable
public class PackageInfo {

    @Enumerated(EnumType.STRING)
    private PackageType packageType = PackageType.PARCEL;

    private String description;
    private Double weight = 1.0; // in kg

    @Enumerated(EnumType.STRING)
    private DeliveryPriority priority = DeliveryPriority.STANDARD;

    private String dimensions;

    public PackageInfo() {}

    public PackageInfo(PackageType packageType, String description, Double weight, DeliveryPriority priority, String dimensions) {
        this.packageType = packageType;
        this.description = description;
        this.weight = weight;
        this.priority = priority;
        this.dimensions = dimensions;
    }

    public PackageType getPackageType() { return packageType; }
    public void setPackageType(PackageType packageType) { this.packageType = packageType; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Double getWeight() { return weight; }
    public void setWeight(Double weight) { this.weight = weight; }

    public DeliveryPriority getPriority() { return priority; }
    public void setPriority(DeliveryPriority priority) { this.priority = priority; }

    public String getDimensions() { return dimensions; }
    public void setDimensions(String dimensions) { this.dimensions = dimensions; }
}
