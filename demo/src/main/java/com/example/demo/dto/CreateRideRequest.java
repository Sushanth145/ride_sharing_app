package com.example.demo.dto;
public record CreateRideRequest(String riderId, LocationRequest pickup, LocationRequest drop) { }
