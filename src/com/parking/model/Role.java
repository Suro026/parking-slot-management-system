package com.parking.model;

public enum Role {
    ADMIN("Administrator"),
    ATTENDANT("Attendant");

    private final String label;
    Role(String label) { this.label = label; }
    public String getLabel() { return label; }
    @Override public String toString() { return label; }
}
