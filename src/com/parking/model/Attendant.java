package com.parking.model;

/*
 * Attendant - gate par baithne wala staff.
 * Check-in, check-out, history aur reports use kar sakta hai, lekin admin wale kaam nahi.
 */
public class Attendant extends User {

    public Attendant(String username, String passwordHash, String fullName) {
        super(username, passwordHash, fullName);
    }

    @Override
    public String getRole() {
        return "ATTENDANT";
    }

    @Override
    public boolean canAdminister() {
        return false;   // attendant ko admin kaam allowed nahi
    }
}
