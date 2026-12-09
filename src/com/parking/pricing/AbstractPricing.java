package com.parking.pricing;

import com.parking.model.VehicleType;
import java.time.Duration;

/*
 * AbstractPricing - fee calculation ka POORA ALGORITHM yahin likha hai.
 * TEMPLATE METHOD PATTERN: steps parent me fix hain (calculate method "final" hai, koi badal nahi sakta);
 *   sirf do chhoti cheezein (grace minutes aur daily cap) child class batati hai.
 *
 * Fee ke rules:
 *   1) Grace period ke andar (default 10 min) -> fee 0
 *   2) Warna minutes ko ghanton me round-UP karo (61 min = 2 ghante)
 *   3) Har poore din (24 ghante) ka charge = rate x cap ghante (daily cap)
 *   4) Bache hue ghanton ka charge = min(ghante x rate, daily cap)
 */
public abstract class AbstractPricing implements PricingStrategy {

    // Child class batayegi: kitne minute free
    protected abstract int getGraceMinutes();

    // Child class batayegi: ek din me maximum kitne ghante ka charge lagega
    protected abstract int getDailyCapHours();

    @Override
    public final double calculate(VehicleType type, Duration parked) {
        long minutes = Math.max(0, parked.toMinutes());     // negative time na ho

        // Step 1: grace period me hai to free
        if (minutes <= getGraceMinutes()) {
            return 0;
        }

        // Step 2: minutes ko ghanton me round up (Math.ceil = upar ki taraf round)
        long hours = (long) Math.ceil(minutes / 60.0);

        double rate = type.getRatePerHour();
        double dailyCap = rate * getDailyCapHours();        // ek din ka max charge

        // Step 3: poore din aur bache hue ghante alag karo
        long fullDays = hours / 24;
        long remainingHours = hours % 24;

        // Step 4: fee = poore dino ka cap + (bache ghanton ka charge, par cap se zyada nahi)
        double fee = fullDays * dailyCap + Math.min(remainingHours * rate, dailyCap);

        return Math.round(fee);                             // poore rupaye me
    }
}
