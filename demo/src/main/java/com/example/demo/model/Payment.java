package com.example.demo.model;
import java.math.BigDecimal;
import java.time.Instant;
public record Payment(String id, String rideId, BigDecimal amount, PaymentStatus status, Instant createdAt) implements java.io.Serializable { }
