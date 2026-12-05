package com.parking.model;

/** Abstract system user; concrete roles decide what they may do. */
public abstract class User {

    private final String username;
    private final String passwordHash;
    private final String fullName;

    protected User(String username, String passwordHash, String fullName) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.fullName = fullName;
    }

    public abstract Role getRole();

    /** Can this user add/delete slots, manage users and change pricing? */
    public abstract boolean canAdminister();

    public String getUsername() { return username; }
    public String getPasswordHash() { return passwordHash; }
    public String getFullName() { return fullName; }

    @Override
    public String toString() { return fullName + " (" + getRole().getLabel() + ")"; }
}
