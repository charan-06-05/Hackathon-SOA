package com.swiftdispatch.shipment.model;

import jakarta.persistence.Embeddable;

@Embeddable
public class SenderInfo {
    private String senderName;
    private String senderPhone;
    private String senderAddress;
    private String senderCity;
    private String senderState;
    private String senderPincode;
    private Double senderLat = 0.0;
    private Double senderLng = 0.0;

    public SenderInfo() {}

    public SenderInfo(String senderName, String senderPhone, String senderAddress, String senderCity, String senderState, String senderPincode, Double senderLat, Double senderLng) {
        this.senderName = senderName;
        this.senderPhone = senderPhone;
        this.senderAddress = senderAddress;
        this.senderCity = senderCity;
        this.senderState = senderState;
        this.senderPincode = senderPincode;
        this.senderLat = senderLat;
        this.senderLng = senderLng;
    }

    public String getSenderName() { return senderName; }
    public void setSenderName(String senderName) { this.senderName = senderName; }

    public String getSenderPhone() { return senderPhone; }
    public void setSenderPhone(String senderPhone) { this.senderPhone = senderPhone; }

    public String getSenderAddress() { return senderAddress; }
    public void setSenderAddress(String senderAddress) { this.senderAddress = senderAddress; }

    public String getSenderCity() { return senderCity; }
    public void setSenderCity(String senderCity) { this.senderCity = senderCity; }

    public String getSenderState() { return senderState; }
    public void setSenderState(String senderState) { this.senderState = senderState; }

    public String getSenderPincode() { return senderPincode; }
    public void setSenderPincode(String senderPincode) { this.senderPincode = senderPincode; }

    public Double getSenderLat() { return senderLat; }
    public void setSenderLat(Double senderLat) { this.senderLat = senderLat; }

    public Double getSenderLng() { return senderLng; }
    public void setSenderLng(Double senderLng) { this.senderLng = senderLng; }
}
