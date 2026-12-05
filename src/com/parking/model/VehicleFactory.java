package com.parking.model;

/** Factory that builds the right Vehicle subclass for a given type (polymorphism). */
public final class VehicleFactory {

    private VehicleFactory() { }

    public static Vehicle create(VehicleType type, String plate, String owner, String phone) {
        return switch (type) {
            case CAR -> new Car(plate, owner, phone);
            case BIKE -> new Bike(plate, owner, phone);
            case TRUCK -> new Truck(plate, owner, phone);
            case EV -> new ElectricCar(plate, owner, phone);
        };
    }
}
