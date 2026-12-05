package com.parking.model;

/**
 * Categories of vehicles the parking lot supports.
 * Each constant carries a display label, a one-letter slot code and a default hourly rate.
 */
public enum VehicleType {
    CAR("Car", "C", 30),
    BIKE("Bike", "B", 15),
    TRUCK("Truck", "T", 60),
    EV("Electric Car", "E", 40);

    private final String label;
    private final String code;
    private final double defaultRate;

    VehicleType(String label, String code, double defaultRate) {
        this.label = label;
        this.code = code;
        this.defaultRate = defaultRate;
    }

    public String getLabel() { return label; }
    public String getCode() { return code; }
    public double getDefaultRate() { return defaultRate; }

    @Override
    public String toString() { return label; }
}
