package com.parking.model;

/*
 * VehicleType - gaadi ke type ki list (enum).
 * Kyun: Car/Bike/Truck ko string se likhne par galti ho sakti hai ("car" vs "Car"),
 *       enum use karne se sirf yehi 3 values possible hain.
 * Har type ke saath uska per-hour rate bhi jod diya hai, taaki fee calculation me kaam aaye.
 * Kaun use karta hai: Vehicle, ParkingSlot, Ticket, StandardPricing, CheckInPanel.
 */
public enum VehicleType {

    // Naam("screen par dikhne wala naam", rate per hour in rupees)
    CAR("Car", 30),
    BIKE("Bike", 15),
    TRUCK("Truck", 60);

    private final String label;        // screen par dikhane ka naam
    private final double ratePerHour;  // 1 ghante ka charge

    // enum ka constructor - upar ke CAR/BIKE/TRUCK yahin se bante hain
    VehicleType(String label, double ratePerHour) {
        this.label = label;
        this.ratePerHour = ratePerHour;
    }

    public String getLabel() {
        return label;
    }

    public double getRatePerHour() {
        return ratePerHour;
    }

    // Combo box me label dikhane ke liye (toString override kiya)
    @Override
    public String toString() {
        return label;
    }
}
