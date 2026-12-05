package com.parking.pricing;

import com.parking.service.Settings;

/** Weekend tariff: method overriding changes multiplier and name. */
public class WeekendPricing extends StandardPricing {

    public WeekendPricing(Settings settings) { super(settings); }

    @Override
    protected double multiplier() { return 1.0 + settings.getWeekendSurchargePercent() / 100.0; }

    @Override
    public String getName() { return "Weekend (+" + settings.getWeekendSurchargePercent() + "%)"; }
}
