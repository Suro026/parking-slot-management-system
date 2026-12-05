package com.parking.util;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Formatting helpers shared by the UI. */
public final class Format {

    public static final String RUPEE = "₹";
    public static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a", Locale.ENGLISH);
    public static final DateTimeFormatter SHORT = DateTimeFormatter.ofPattern("dd MMM, hh:mm a", Locale.ENGLISH);
    public static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH);
    public static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("dd MMM", Locale.ENGLISH);

    private Format() { }

    public static String money(double v) {
        return RUPEE + String.format(Locale.ENGLISH, "%,.0f", v);
    }

    public static String duration(Duration d) {
        long m = Math.max(0, d.toMinutes());
        long days = m / 1440, hours = (m % 1440) / 60, mins = m % 60;
        if (days > 0) return days + "d " + hours + "h " + mins + "m";
        if (hours > 0) return hours + "h " + mins + "m";
        return mins + " min";
    }

    public static String dateTime(LocalDateTime t) {
        return t == null ? "-" : t.format(DATE_TIME);
    }

    public static String shortDateTime(LocalDateTime t) {
        return t == null ? "-" : t.format(SHORT);
    }
}
