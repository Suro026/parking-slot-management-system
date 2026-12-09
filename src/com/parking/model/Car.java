package com.parking.model;

/*
 * Car - Vehicle ka child class (INHERITANCE: Car "is a" Vehicle).
 * plate, owner, phone Vehicle se mil jaate hain; yahan sirf wo likhna hai jo Car ke liye alag hai.
 */
public class Car extends Vehicle {

    public Car(String plate, String ownerName, String phone) {
        super(plate, ownerName, phone);   // super = parent class (Vehicle) ka constructor call
    }

    @Override   // OVERRIDING: parent ke abstract method ko yahan apne hisaab se likha
    public VehicleType getType() {
        return VehicleType.CAR;
    }

    @Override
    public int getWheels() {
        return 4;
    }
}
