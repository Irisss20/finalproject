package com.example.delivery_service.dto;

public class CourierLocationUpdate {
    private Long courierId;
    private String courierName;
    private Double latitude;
    private Double longitude;
    private String status;
    private String transportType;

    public CourierLocationUpdate() {}

    public CourierLocationUpdate(Long courierId, String courierName, Double latitude, 
                                Double longitude, String status, String transportType) {
        this.courierId = courierId;
        this.courierName = courierName;
        this.latitude = latitude;
        this.longitude = longitude;
        this.status = status;
        this.transportType = transportType;
    }

    public Long getCourierId() { return courierId; }
    public void setCourierId(Long courierId) { this.courierId = courierId; }
    public String getCourierName() { return courierName; }
    public void setCourierName(String courierName) { this.courierName = courierName; }
    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }
    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getTransportType() { return transportType; }
    public void setTransportType(String transportType) { this.transportType = transportType; }
}
