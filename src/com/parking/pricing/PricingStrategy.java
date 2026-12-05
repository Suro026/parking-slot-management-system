package com.parking.pricing;

import com.parking.model.VehicleType;
import java.time.Duration;

/** Strategy pattern: different tariffs plug in behind one interface. */
public interface PricingStrategy {
    double calculate(VehicleType type, Duration parked);
    String getName();
}
