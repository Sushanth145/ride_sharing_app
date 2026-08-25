package com.example.demo.service;
import java.util.List; import com.example.demo.dto.*; import com.example.demo.model.Ride;
public interface RideService { Ride create(CreateRideRequest request, String idempotencyKey); Ride get(String id); List<Ride> byRider(String riderId); List<Ride> byDriver(String driverId); List<Ride> searching(String driverId); Ride accept(String id, AcceptRideRequest request); Ride start(String id); Ride complete(String id, CompleteRideRequest request); Ride cancel(String id); }
