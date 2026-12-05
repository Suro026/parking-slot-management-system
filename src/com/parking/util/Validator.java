package com.parking.util;

import com.parking.exception.InvalidInputException;
import java.util.regex.Pattern;

/** Central input validation (overloaded helpers + regular expressions). */
public final class Validator {

    private static final Pattern PLATE = Pattern.compile("^[A-Z]{2}\\d{1,2}[A-Z]{0,3}\\d{4}$");
    private static final Pattern PHONE = Pattern.compile("^[6-9]\\d{9}$");
    private static final Pattern NAME = Pattern.compile("^[A-Za-z][A-Za-z .'-]{1,39}$");
    private static final Pattern USERNAME = Pattern.compile("^[a-z0-9_]{3,16}$");

    private Validator() { }

    /** Upper-cases and strips spaces/dashes, then checks the Indian plate format. */
    public static String plate(String raw) throws InvalidInputException {
        String p = normalizePlate(raw);
        if (!PLATE.matcher(p).matches()) {
            throw new InvalidInputException("Enter a valid plate number, e.g. WB02AB1234.");
        }
        return p;
    }

    public static String normalizePlate(String raw) {
        return raw == null ? "" : raw.toUpperCase().replaceAll("[\\s-]", "");
    }

    public static String phone(String raw) throws InvalidInputException {
        String p = raw == null ? "" : raw.trim();
        if (!PHONE.matcher(p).matches()) {
            throw new InvalidInputException("Phone must be a 10-digit mobile number starting with 6-9.");
        }
        return p;
    }

    public static String name(String raw) throws InvalidInputException {
        String n = raw == null ? "" : raw.trim().replaceAll("\\s+", " ");
        if (!NAME.matcher(n).matches()) {
            throw new InvalidInputException("Name must be 2-40 letters (spaces, . ' - allowed).");
        }
        return n;
    }

    public static String username(String raw) throws InvalidInputException {
        String u = raw == null ? "" : raw.trim().toLowerCase();
        if (!USERNAME.matcher(u).matches()) {
            throw new InvalidInputException("Username: 3-16 chars, lowercase letters, digits or underscore.");
        }
        return u;
    }

    public static void password(String raw) throws InvalidInputException {
        if (raw == null || raw.length() < 6) {
            throw new InvalidInputException("Password must be at least 6 characters.");
        }
    }

    /** Overload: integer in range. */
    public static int number(String raw, int min, int max, String field) throws InvalidInputException {
        try {
            int v = Integer.parseInt(raw.trim());
            if (v < min || v > max) throw new NumberFormatException();
            return v;
        } catch (NumberFormatException e) {
            throw new InvalidInputException(field + " must be a whole number between " + min + " and " + max + ".");
        }
    }

    /** Overload: decimal in range. */
    public static double number(String raw, double min, double max, String field) throws InvalidInputException {
        try {
            double v = Double.parseDouble(raw.trim());
            if (v < min || v > max) throw new NumberFormatException();
            return v;
        } catch (NumberFormatException e) {
            throw new InvalidInputException(field + " must be a number between " + min + " and " + max + ".");
        }
    }
}
