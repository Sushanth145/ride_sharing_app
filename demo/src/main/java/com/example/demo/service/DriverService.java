package com.example.demo.service;
import java.util.List; import com.example.demo.dto.*; import com.example.demo.model.*;
public interface DriverService { Driver create(DriverRequest request); Driver get(String id); Driver findByName(String name); Driver updateStatus(String id, DriverStatus status); Driver updateLocation(String id, Location location); boolean reserve(String id); void release(String id); List<Driver> nearbyAvailable(Location pickup, double radiusKm); }
