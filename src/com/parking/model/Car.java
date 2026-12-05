package com.parking.model;

/** A standard four wheeler. */
public class Car extends Vehicle {

    public Car(String plate, String owner, String phone) {
        super(plate, owner, phone);
    }

    @Override
    public VehicleType getType() { return VehicleType.CAR; }

    @Override
    public String describe() { return "Car"; }
}
