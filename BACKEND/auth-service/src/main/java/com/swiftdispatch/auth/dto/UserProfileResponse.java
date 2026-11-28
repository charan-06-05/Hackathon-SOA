package com.swiftdispatch.auth.dto;

import com.swiftdispatch.auth.model.Role;
import com.swiftdispatch.auth.model.User;

public class UserProfileResponse {
    private String id;
    private String fullName;
    private String email;
    private String phone;
    private Role role;
    private String status;
    private String createdAt;
    private String avatarUrl;
    private String address;
    private String city;
    private String state;
    private String pincode;
    private String vehicleType;
    private String vehiclePlate;
    private String department;
    private String companyName;

    public UserProfileResponse() {}

    public static UserProfileResponse fromUser(User user) {
        UserProfileResponse res = new UserProfileResponse();
        res.id = user.getId();
        res.fullName = user.getFullName();
        res.email = user.getEmail();
        res.phone = user.getPhone();
        res.role = user.getRole();
        res.status = user.getStatus();
        res.createdAt = user.getCreatedAt();
        res.avatarUrl = user.getAvatarUrl();
        res.address = user.getAddress();
        res.city = user.getCity();
        res.state = user.getState();
        res.pincode = user.getPincode();
        res.vehicleType = user.getVehicleType();
        res.vehiclePlate = user.getVehiclePlate();
        res.department = user.getDepartment();
        res.companyName = user.getCompanyName();
        return res;
    }

    public String getId() { return id; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public Role getRole() { return role; }
    public String getStatus() { return status; }
    public String getCreatedAt() { return createdAt; }
    public String getAvatarUrl() { return avatarUrl; }
    public String getAddress() { return address; }
    public String getCity() { return city; }
    public String getState() { return state; }
    public String getPincode() { return pincode; }
    public String getVehicleType() { return vehicleType; }
    public String getVehiclePlate() { return vehiclePlate; }
    public String getDepartment() { return department; }
    public String getCompanyName() { return companyName; }
}
