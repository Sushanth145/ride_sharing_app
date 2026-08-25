package com.example.demo.service;
import java.math.BigDecimal;
import com.example.demo.model.Location;
public interface FareCalculator { BigDecimal estimate(Location pickup, Location drop); BigDecimal finalFare(Location pickup, Location drop, int minutes); }
