package com.swiftdispatch.shipment.dto;

import com.swiftdispatch.shipment.model.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class CreateShipmentRequest {

    private String customerId;
    private String customerName;
    private String customerEmail;
    private String customerPhone;

    @NotNull(message = "Sender details required")
    private SenderInfo sender;

    @NotNull(message = "Receiver details required")
    private ReceiverInfo receiver;

    @NotNull(message = "Package details required")
    @com.fasterxml.jackson.annotation.JsonAlias({"packageDetails", "package"})
    private PackageInfo packageInfo;

    private String notes;
    private Double price;

    public CreateShipmentRequest() {}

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

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }
}
