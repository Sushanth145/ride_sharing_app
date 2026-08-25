package com.example.demo.service;
import java.math.BigDecimal;
import java.math.RoundingMode;
import org.springframework.stereotype.Component;
import com.example.demo.model.Location;
@Component
public class StandardFareCalculator implements FareCalculator {
    private static final BigDecimal BASE = BigDecimal.valueOf(50), PER_KM = BigDecimal.valueOf(15), PER_MINUTE = BigDecimal.valueOf(2);
    public BigDecimal estimate(Location pickup, Location drop) { return calculate(pickup, drop, 0); }
    public BigDecimal finalFare(Location pickup, Location drop, int minutes) { if (minutes < 0) throw new IllegalArgumentException("durationMinutes cannot be negative"); return calculate(pickup, drop, minutes); }
    private BigDecimal calculate(Location pickup, Location drop, int minutes) { return BASE.add(PER_KM.multiply(BigDecimal.valueOf(pickup.distanceKmTo(drop)))).add(PER_MINUTE.multiply(BigDecimal.valueOf(minutes))).setScale(2, RoundingMode.HALF_UP); }
}
