package com.parking.pricing;

/*
 * StandardPricing - roz ka normal tariff.
 * AbstractPricing ka algorithm use karti hai, sirf do values deti hai:
 *   grace = 10 minute, daily cap = 10 ghante.
 * (Weekend surcharge abhi future work me hai; wo ek nayi child class se aa jayega.)
 */
public class StandardPricing extends AbstractPricing {

    @Override
    protected int getGraceMinutes() {
        return 10;
    }

    @Override
    protected int getDailyCapHours() {
        return 10;
    }
}
