package com.parking.model;

/*
 * VehicleFactory - FACTORY PATTERN.
 * Kaam: type dekh kar sahi object (Car / Bike / Truck) bana kar dena.
 * Fayda: baaki code ko "new Car(...)" likhna nahi padta, sirf VehicleFactory.create(...) bulana hai.
 *        Kal naya type aaye to sirf yahin ek line badhani hogi.
 */
public class VehicleFactory {

    // static method: object banaye bina seedha VehicleFactory.create(...) se bula sakte hain
    public static Vehicle create(VehicleType type, String plate, String owner, String phone) {
        switch (type) {
            case CAR:
                return new Car(plate, owner, phone);
            case BIKE:
                return new Bike(plate, owner, phone);
            default:                 // TRUCK
                return new Truck(plate, owner, phone);
        }
    }
}
