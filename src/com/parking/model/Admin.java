package com.parking.model;

public class Admin extends User {
    public Admin(String username, String passwordHash, String fullName) {
        super(username, passwordHash, fullName);
    }
    @Override public Role getRole() { return Role.ADMIN; }
    @Override public boolean canAdminister() { return true; }
}
