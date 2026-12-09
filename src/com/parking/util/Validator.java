package com.parking.util;

import com.parking.exception.InvalidInputException;

/*
 * Validator - user ke dale hue data ko check karne wali class.
 * Kyun: galat data (jaise phone me alphabets) file me chala gaya to program ya report kharab ho sakti hai.
 * Har method sahi data ko "saaf karke" wapas deta hai, galat ho to InvalidInputException throw karta hai.
 * Regex (pattern) use kiya hai: matches() batata hai ki text pattern se match karta hai ya nahi.
 * Kaun use karta hai: ParkingService (check-in) aur AuthService (naya user banate waqt).
 */
public class Validator {

    // Plate pattern: 2 letters + 1/2 digits + 0 se 3 letters + 4 digits  (jaise WB02AB1234)
    private static final String PLATE_PATTERN = "^[A-Z]{2}\\d{1,2}[A-Z]{0,3}\\d{4}$";

    // Phone: 10 digit, pehla digit 6 se 9 ke beech (Indian mobile)
    private static final String PHONE_PATTERN = "^[6-9]\\d{9}$";

    // Naam: sirf letters, space, dot, apostrophe, hyphen. 2 se 40 characters.
    // IMPORTANT: comma allowed nahi hai, isliye CSV file me naam se line kabhi nahi tootegi.
    private static final String NAME_PATTERN = "^[A-Za-z][A-Za-z .'-]{1,39}$";

    // Username: chhote letters, digits, underscore; 3 se 16 characters
    private static final String USERNAME_PATTERN = "^[a-z0-9_]{3,16}$";

    // Plate ko saaf karo: space/dash hatao aur capital karo, phir pattern check karo
    public static String plate(String raw) throws InvalidInputException {
        if (raw == null) {
            throw new InvalidInputException("Enter a valid plate number, e.g. WB02AB1234.");
        }
        String p = raw.trim().toUpperCase().replace(" ", "").replace("-", "");
        if (!p.matches(PLATE_PATTERN)) {
            throw new InvalidInputException("Enter a valid plate number, e.g. WB02AB1234.");
        }
        return p;
    }

    public static String phone(String raw) throws InvalidInputException {
        String p = (raw == null) ? "" : raw.trim();
        if (!p.matches(PHONE_PATTERN)) {
            throw new InvalidInputException("Phone must be a 10-digit mobile number starting with 6-9.");
        }
        return p;
    }

    public static String name(String raw) throws InvalidInputException {
        String n = (raw == null) ? "" : raw.trim();
        if (!n.matches(NAME_PATTERN)) {
            throw new InvalidInputException("Name must be 2-40 letters (spaces, . ' - allowed).");
        }
        return n;
    }

    public static String username(String raw) throws InvalidInputException {
        String u = (raw == null) ? "" : raw.trim();
        if (!u.matches(USERNAME_PATTERN)) {
            throw new InvalidInputException("Username must be 3-16 characters: a-z, 0-9 or _.");
        }
        return u;
    }

    public static String password(String raw) throws InvalidInputException {
        if (raw == null || raw.length() < 6) {
            throw new InvalidInputException("Password must be at least 6 characters.");
        }
        return raw;
    }
}
