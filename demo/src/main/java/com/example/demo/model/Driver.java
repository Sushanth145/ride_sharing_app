package com.example.demo.model;
import java.time.Instant;
public record Driver(String id, String name, String licenseNumber, String vehicleNumber, DriverStatus status, Location location, double rating, Instant createdAt) implements java.io.Serializable {
    public Driver withStatus(DriverStatus value) { return new Driver(id, name, licenseNumber, vehicleNumber, value, location, rating, createdAt); }
    public Driver withLocation(Location value) { return new Driver(id, name, licenseNumber, vehicleNumber, status, value, rating, createdAt); }
}
