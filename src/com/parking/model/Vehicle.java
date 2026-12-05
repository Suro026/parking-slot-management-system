package com.parking.model;

/**
 * Abstract base class for every vehicle that can be parked.
 * Demonstrates abstraction, encapsulation and constructor overloading.
 */
public abstract class Vehicle implements Comparable<Vehicle> {

    private final String plateNumber;
    private String ownerName;
    private String phone;

    /** Overloaded constructor: plate only. */
    protected Vehicle(String plateNumber) {
        this(plateNumber, "Unknown", "");
    }

    /** Overloaded constructor: plate and owner. */
    protected Vehicle(String plateNumber, String ownerName) {
        this(plateNumber, ownerName, "");
    }

    /** Full constructor. */
    protected Vehicle(String plateNumber, String ownerName, String phone) {
        this.plateNumber = plateNumber;
        this.ownerName = ownerName;
        this.phone = phone;
    }

    /** Each concrete vehicle reports its own category. */
    public abstract VehicleType getType();

    /** Each concrete vehicle supplies a human readable description. */
    public abstract String describe();

    /** Number of wheels, overridden where it differs. */
    public int getWheels() { return 4; }

    public String getPlateNumber() { return plateNumber; }
    public String getOwnerName() { return ownerName; }
    public String getPhone() { return phone; }
    public void setOwnerName(String ownerName) { this.ownerName = ownerName; }
    public void setPhone(String phone) { this.phone = phone; }

    @Override
    public int compareTo(Vehicle other) {
        return plateNumber.compareTo(other.plateNumber);
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Vehicle v && v.plateNumber.equals(plateNumber);
    }

    @Override
    public int hashCode() { return plateNumber.hashCode(); }

    @Override
    public String toString() { return describe() + " [" + plateNumber + "]"; }
}
