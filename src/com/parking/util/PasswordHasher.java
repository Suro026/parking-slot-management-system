package com.parking.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

/*
 * PasswordHasher - password ko safe tareeke se save karne ke liye.
 * Idea: password seedha file me likhna galat hai (koi bhi file khol kar padh lega).
 *   Isliye hum password ka SHA-256 HASH banate hain (ek taraf ka scramble, wapas password nahi nikalta).
 *   Saath me ek random "salt" jodte hain taaki do users ka same password hone par bhi hash alag aaye.
 * File me format: salt$hash   (dono Base64 text me)
 * Login ke waqt: wahi salt le kar entered password ka hash dobara banao, aur file wale hash se compare karo.
 */
public class PasswordHasher {

    // Naya password save karne ke liye: random salt banao + hash karo
    public static String hash(String password) {
        byte[] salt = new byte[16];              // 16 random bytes
        new SecureRandom().nextBytes(salt);      // SecureRandom = bharosemand random generator
        String saltText = Base64.getEncoder().encodeToString(salt);
        return saltText + "$" + sha256(salt, password);
    }

    // Login ke waqt: entered password stored hash se match karta hai ya nahi
    public static boolean matches(String password, String stored) {
        String[] parts = stored.split("\\$");    // "$" ke aadhar par salt aur hash alag karo
        if (parts.length != 2) {
            return false;                        // file me kuch gadbad hai
        }
        byte[] salt = Base64.getDecoder().decode(parts[0]);
        return sha256(salt, password).equals(parts[1]);
    }

    // Andar ka kaam: salt + password ko jod kar SHA-256 nikalna
    private static String sha256(byte[] salt, String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(salt);
            byte[] result = md.digest(password.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(result);
        } catch (NoSuchAlgorithmException e) {
            // SHA-256 har Java me hota hai, isliye ye kabhi nahi hona chahiye
            throw new IllegalStateException(e);
        }
    }
}
