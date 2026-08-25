package com.example.demo.service;
import static org.junit.jupiter.api.Assertions.*; import org.junit.jupiter.api.Test; import com.example.demo.model.Location;
class StandardFareCalculatorTest {@Test void fareIncludesBaseDistanceAndDuration(){var f=new StandardFareCalculator().finalFare(new Location(17.3850,78.4867),new Location(17.4401,78.3489),20);assertTrue(f.doubleValue()>90);}}
