package com.parking.model;

/*
 * ParkingSlot - parking ka ek bay (jagah).
 * Har bay ka ek id hota hai (jaise F1-C01), floor number, kis type ki gaadi ke liye hai,
 * aur abhi khaali hai ya bhara hua.
 * Saved file: slots.csv
 */
public class ParkingSlot {

    private final String id;           // unique code, jaise F1-C01 (Floor1-Car-01)
    private final int floor;           // floor number
    private final VehicleType type;    // is bay me kis type ki gaadi khadi ho sakti hai
    private boolean occupied;          // true = bhara hua, false = khaali
    private String currentPlate;       // abhi kaunsi gaadi khadi hai (khaali ho to "")

    public ParkingSlot(String id, int floor, VehicleType type) {
        this.id = id;
        this.floor = floor;
        this.type = type;
        this.occupied = false;
        this.currentPlate = "";
    }

    public String getId() {
        return id;
    }

    public int getFloor() {
        return floor;
    }

    public VehicleType getType() {
        return type;
    }

    public boolean isOccupied() {
        return occupied;
    }

    public String getCurrentPlate() {
        return currentPlate;
    }

    // Gaadi aayi: bay ko bhara hua mark karo
    public void occupy(String plate) {
        this.occupied = true;
        this.currentPlate = plate;
    }

    // Gaadi gayi: bay ko khaali mark karo
    public void release() {
        this.occupied = false;
        this.currentPlate = "";
    }
}
