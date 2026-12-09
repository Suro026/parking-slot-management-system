package com.parking.pricing;

import com.parking.model.VehicleType;
import java.time.Duration;

/*
 * PricingStrategy - fee nikalne ka "contract" (INTERFACE).
 * Interface me sirf method ka naam likha hota hai, kaam nahi. Kaam wo class karti hai jo ise implement kare.
 * STRATEGY PATTERN: kal ko weekend ya festival ka alag fee chahiye to nayi class bana do
 *   jo is interface ko implement kare; baaki program (ParkingService) ko badalna nahi padega.
 */
public interface PricingStrategy {

    // gaadi kitni der khadi rahi (parked) aur kis type ki thi -> fee kitni hui (rupees)
    double calculate(VehicleType type, Duration parked);
}
