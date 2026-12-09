package com.parking.model;

/*
 * Vehicle - ek gaadi ki basic details (ABSTRACT CLASS).
 * Abstract kyun? Kyunki "sirf Vehicle" jaisi koi gaadi real life me nahi hoti,
 *   hamesha Car, Bike ya Truck hoti hai. Isliye is class ka object seedha nahi banega.
 * Car, Bike, Truck is class ko extend karte hain (INHERITANCE).
 * Common cheezein (plate, owner, phone) yahin ek baar likhi hain, bacchon me dubara nahi.
 */
public abstract class Vehicle {

    // private = ENCAPSULATION: bahar se seedha change nahi kar sakte, sirf getter se padh sakte hain
    private final String plate;      // number plate, jaise WB02AB1234
    private final String ownerName;  // gaadi malik ka naam
    private final String phone;      // malik ka mobile number

    public Vehicle(String plate, String ownerName, String phone) {
        this.plate = plate;
        this.ownerName = ownerName;
        this.phone = phone;
    }

    public String getPlate() {
        return plate;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public String getPhone() {
        return phone;
    }

    // Abstract methods: har child class ko inhe apne tareeke se likhna ZAROORI hai
    public abstract VehicleType getType();   // ye gaadi Car hai, Bike hai ya Truck

    public abstract int getWheels();         // kitne pahiye (polymorphism ka example)
}
