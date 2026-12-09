package com.parking.model;

/*
 * User - software chalane wale staff ka account (ABSTRACT CLASS).
 * Do tarah ke user hain: Admin aur Attendant. Dono is class ko extend karte hain.
 * Password kabhi seedha save nahi hota, sirf uska hash (salt$hash) save hota hai.
 * Saved file: users.csv
 */
public abstract class User {

    private final String username;       // login naam, jaise admin
    private final String passwordHash;   // salt$hash form me (PasswordHasher banata hai)
    private final String fullName;       // pura naam, screen par dikhane ke liye

    public User(String username, String passwordHash, String fullName) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.fullName = fullName;
    }

    public String getUsername() { return username; }
    public String getPasswordHash() { return passwordHash; }
    public String getFullName() { return fullName; }

    // Abstract: Admin "ADMIN" dega, Attendant "ATTENDANT" (file me role isi se save hota hai)
    public abstract String getRole();

    // Abstract: admin wale kaam (bay add/delete, staff manage) kaun kar sakta hai
    public abstract boolean canAdminister();
}
