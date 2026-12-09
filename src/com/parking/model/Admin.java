package com.parking.model;

/*
 * Admin - poora control wala user (owner / supervisor).
 * Bay add-delete aur staff accounts manage kar sakta hai.
 */
public class Admin extends User {

    public Admin(String username, String passwordHash, String fullName) {
        super(username, passwordHash, fullName);
    }

    @Override
    public String getRole() {
        return "ADMIN";
    }

    @Override
    public boolean canAdminister() {
        return true;    // admin ko sab allowed hai
    }
}
