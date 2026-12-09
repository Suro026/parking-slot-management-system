package com.parking.model;

/*
 * Bike - Vehicle ka child class. Car jaisa hi hai, bas type aur pahiye alag hain.
 */
public class Bike extends Vehicle {

    public Bike(String plate, String ownerName, String phone) {
        super(plate, ownerName, phone);
    }

    @Override
    public VehicleType getType() {
        return VehicleType.BIKE;
    }

    @Override
    public int getWheels() {
        return 2;
    }
}
