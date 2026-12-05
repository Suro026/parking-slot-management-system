package com.parking.model;

public class Attendant extends User {
    public Attendant(String username, String passwordHash, String fullName) {
        super(username, passwordHash, fullName);
    }
    @Override public Role getRole() { return Role.ATTENDANT; }
    @Override public boolean canAdminister() { return false; }
}
