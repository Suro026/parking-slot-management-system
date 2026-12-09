package com.parking.model;

/*
 * Truck - Vehicle ka child class. Truck ke 6 pahiye maane gaye hain.
 */
public class Truck extends Vehicle {

    public Truck(String plate, String ownerName, String phone) {
        super(plate, ownerName, phone);
    }

    @Override
    public VehicleType getType() {
        return VehicleType.TRUCK;
    }

    @Override
    public int getWheels() {
        return 6;
    }
}
