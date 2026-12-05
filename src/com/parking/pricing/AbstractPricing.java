package com.parking.pricing;

import com.parking.model.VehicleType;
import com.parking.service.Settings;
import java.time.Duration;

/**
 * Template method: the billing algorithm is fixed here (grace period, hourly
 * rounding, daily cap); subclasses only decide the price multiplier.
 */
public abstract class AbstractPricing implements PricingStrategy {

    protected final Settings settings;

    protected AbstractPricing(Settings settings) { this.settings = settings; }

    protected abstract double multiplier();

    @Override
    public final double calculate(VehicleType type, Duration parked) {
        long minutes = Math.max(0, parked.toMinutes());
        if (minutes <= settings.getGraceMinutes()) return 0;
        long hours = (long) Math.ceil(minutes / 60.0);
        double rate = settings.getRate(type);
        double dailyCap = rate * settings.getDailyCapHours();
        long fullDays = hours / 24;
        long remainder = hours % 24;
        double fee = fullDays * dailyCap + Math.min(remainder * rate, dailyCap);
        return Math.round(fee * multiplier());
    }
}
