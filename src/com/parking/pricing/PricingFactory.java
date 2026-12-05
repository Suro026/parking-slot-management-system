package com.parking.pricing;

import com.parking.service.Settings;
import java.time.DayOfWeek;
import java.time.LocalDateTime;

public final class PricingFactory {
    private PricingFactory() { }

    public static PricingStrategy forTime(LocalDateTime when, Settings settings) {
        DayOfWeek d = when.getDayOfWeek();
        boolean weekend = d == DayOfWeek.SATURDAY || d == DayOfWeek.SUNDAY;
        return weekend ? new WeekendPricing(settings) : new StandardPricing(settings);
    }
}
