package com.example.demo.model;
import java.math.BigDecimal;
import java.time.Instant;
public record Ride(String id, String riderId, String driverId, Location pickup, Location drop, RideStatus status, BigDecimal estimatedFare, BigDecimal actualFare, Instant createdAt, Instant startedAt, Instant completedAt) implements java.io.Serializable {
    public Ride assign(String value) { return new Ride(id, riderId, value, pickup, drop, RideStatus.DRIVER_ASSIGNED, estimatedFare, actualFare, createdAt, startedAt, completedAt); }
    public Ride start() { return new Ride(id, riderId, driverId, pickup, drop, RideStatus.RIDE_STARTED, estimatedFare, actualFare, createdAt, Instant.now(), completedAt); }
    public Ride paymentPending(BigDecimal fare) { return new Ride(id, riderId, driverId, pickup, drop, RideStatus.PAYMENT_PENDING, estimatedFare, fare, createdAt, startedAt, Instant.now()); }
    public Ride complete() { return new Ride(id, riderId, driverId, pickup, drop, RideStatus.COMPLETED, estimatedFare, actualFare, createdAt, startedAt, completedAt); }
    public Ride cancel() { return new Ride(id, riderId, driverId, pickup, drop, RideStatus.CANCELLED, estimatedFare, actualFare, createdAt, startedAt, completedAt); }
}
