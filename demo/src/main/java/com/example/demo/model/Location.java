package com.example.demo.model;

public record Location(double latitude, double longitude) implements java.io.Serializable {
    public Location {
        if (latitude < -90 || latitude > 90 || longitude < -180 || longitude > 180) throw new IllegalArgumentException("Coordinates are invalid");
    }
    public double distanceKmTo(Location other) {
        double earthRadiusKm = 6371;
        double lat = Math.toRadians(other.latitude - latitude);
        double lon = Math.toRadians(other.longitude - longitude);
        double a = Math.sin(lat / 2) * Math.sin(lat / 2) + Math.cos(Math.toRadians(latitude)) * Math.cos(Math.toRadians(other.latitude)) * Math.sin(lon / 2) * Math.sin(lon / 2);
        return earthRadiusKm * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }
}
