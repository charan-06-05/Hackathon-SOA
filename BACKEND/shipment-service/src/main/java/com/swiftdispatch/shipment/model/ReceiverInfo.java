package com.swiftdispatch.shipment.model;

import jakarta.persistence.Embeddable;

@Embeddable
public class ReceiverInfo {
    private String receiverName;
    private String receiverPhone;
    private String receiverAddress;
    private String receiverCity;
    private String receiverState;
    private String receiverPincode;
    private Double receiverLat = 0.0;
    private Double receiverLng = 0.0;

    public ReceiverInfo() {}

    public ReceiverInfo(String receiverName, String receiverPhone, String receiverAddress, String receiverCity, String receiverState, String receiverPincode, Double receiverLat, Double receiverLng) {
        this.receiverName = receiverName;
        this.receiverPhone = receiverPhone;
        this.receiverAddress = receiverAddress;
        this.receiverCity = receiverCity;
        this.receiverState = receiverState;
        this.receiverPincode = receiverPincode;
        this.receiverLat = receiverLat;
        this.receiverLng = receiverLng;
    }

    public String getReceiverName() { return receiverName; }
    public void setReceiverName(String receiverName) { this.receiverName = receiverName; }

    public String getReceiverPhone() { return receiverPhone; }
    public void setReceiverPhone(String receiverPhone) { this.receiverPhone = receiverPhone; }

    public String getReceiverAddress() { return receiverAddress; }
    public void setReceiverAddress(String receiverAddress) { this.receiverAddress = receiverAddress; }

    public String getReceiverCity() { return receiverCity; }
    public void setReceiverCity(String receiverCity) { this.receiverCity = receiverCity; }

    public String getReceiverState() { return receiverState; }
    public void setReceiverState(String receiverState) { this.receiverState = receiverState; }

    public String getReceiverPincode() { return receiverPincode; }
    public void setReceiverPincode(String receiverPincode) { this.receiverPincode = receiverPincode; }

    public Double getReceiverLat() { return receiverLat; }
    public void setReceiverLat(Double receiverLat) { this.receiverLat = receiverLat; }

    public Double getReceiverLng() { return receiverLng; }
    public void setReceiverLng(Double receiverLng) { this.receiverLng = receiverLng; }
}
