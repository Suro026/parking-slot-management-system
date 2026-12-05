package com.parking.model;

/** Heavy vehicle that needs an oversized bay. */
public class Truck extends Vehicle {

    public Truck(String plate, String owner, String phone) {
        super(plate, owner, phone);
    }

    @Override
    public VehicleType getType() { return VehicleType.TRUCK; }

    @Override
    public String describe() { return "Truck / Heavy vehicle"; }

    @Override
    public int getWheels() { return 6; }
}
