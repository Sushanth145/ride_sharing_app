package com.example.demo.service;
import com.example.demo.model.Payment;
public interface PaymentService { Payment collect(String rideId, java.math.BigDecimal amount); Payment getByRide(String rideId); }
