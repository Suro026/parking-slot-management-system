package com.parking.model;

/** Two wheeler. */
public class Bike extends Vehicle {

    public Bike(String plate, String owner, String phone) {
        super(plate, owner, phone);
    }

    @Override
    public VehicleType getType() { return VehicleType.BIKE; }

    @Override
    public String describe() { return "Bike / Scooter"; }

    @Override
    public int getWheels() { return 2; }
}
