package com.swiftdispatch.shipment.model;

import jakarta.persistence.Embeddable;

@Embeddable
public class LocationCoordinate {
    private Double lat = 0.0;
    private Double lng = 0.0;
    private String address;
    private String cityName;

    public LocationCoordinate() {}

    public LocationCoordinate(Double lat, Double lng, String address, String cityName) {
        this.lat = lat;
        this.lng = lng;
        this.address = address;
        this.cityName = cityName;
    }

    public Double getLat() { return lat; }
    public void setLat(Double lat) { this.lat = lat; }

    public Double getLng() { return lng; }
    public void setLng(Double lng) { this.lng = lng; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getCityName() { return cityName; }
    public void setCityName(String cityName) { this.cityName = cityName; }
}
