package com.swiftdispatch.shipment.dto;

import jakarta.validation.constraints.NotBlank;

public class AssignCourierRequest {

    @NotBlank(message = "Courier ID is required")
    private String courierId;

    private String courierName;
    private String courierPhone;

    public AssignCourierRequest() {}

    public String getCourierId() { return courierId; }
    public void setCourierId(String courierId) { this.courierId = courierId; }

    public String getCourierName() { return courierName; }
    public void setCourierName(String courierName) { this.courierName = courierName; }

    public String getCourierPhone() { return courierPhone; }
    public void setCourierPhone(String courierPhone) { this.courierPhone = courierPhone; }
}
