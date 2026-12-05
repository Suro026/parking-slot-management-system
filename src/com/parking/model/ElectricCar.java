package com.parking.model;

/** Electric car: a Car that needs a charging bay (multilevel inheritance). */
public class ElectricCar extends Car {

    public ElectricCar(String plate, String owner, String phone) {
        super(plate, owner, phone);
    }

    @Override
    public VehicleType getType() { return VehicleType.EV; }

    @Override
    public String describe() { return "Electric Car (charging bay)"; }
}
