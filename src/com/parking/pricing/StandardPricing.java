package com.parking.pricing;

import com.parking.service.Settings;

/** Weekday tariff. */
public class StandardPricing extends AbstractPricing {

    public StandardPricing(Settings settings) { super(settings); }

    @Override protected double multiplier() { return 1.0; }

    @Override public String getName() { return "Standard"; }
}
