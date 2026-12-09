package com.parking.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/*
 * Format - screen par paisa aur time sundar dikhane ke chhote helper methods.
 * Kyun alag class: ye kaam kai screens me chahiye, har jagah dobara likhne se achha ek jagah likho.
 */
public class Format {

    // Time ka format: 07-12-2026 14:30
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    // 90.0 -> "Rs 90"   (poore rupaye, decimal nahi)
    public static String money(double amount) {
        return "Rs " + Math.round(amount);
    }

    // Time ko text me badlo; null ho (gaadi abhi andar hai) to "-" dikhao
    public static String time(LocalDateTime t) {
        if (t == null) {
            return "-";
        }
        return t.format(TIME_FORMAT);
    }
}
