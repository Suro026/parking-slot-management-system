package com.parking.model;

import com.parking.exception.SlotUnavailableException;

/** A single parking bay. State changes go through guarded methods (encapsulation). */
public class ParkingSlot {

    private final String id;
    private final int floor;
    private final VehicleType type;
    private SlotStatus status;
    private String currentPlate;   // plate parked here, if OCCUPIED
    private String reservedFor;    // plate this slot is held for, if RESERVED

    public ParkingSlot(String id, int floor, VehicleType type) {
        this(id, floor, type, SlotStatus.AVAILABLE, "", "");
    }

    public ParkingSlot(String id, int floor, VehicleType type, SlotStatus status,
                       String currentPlate, String reservedFor) {
        this.id = id;
        this.floor = floor;
        this.type = type;
        this.status = status;
        this.currentPlate = currentPlate == null ? "" : currentPlate;
        this.reservedFor = reservedFor == null ? "" : reservedFor;
    }

    public void occupy(String plate) throws SlotUnavailableException {
        boolean heldForThisVehicle = status == SlotStatus.RESERVED && reservedFor.equalsIgnoreCase(plate);
        if (status != SlotStatus.AVAILABLE && !heldForThisVehicle) {
            throw new SlotUnavailableException("Slot " + id + " is " + status.getLabel().toLowerCase() + ".");
        }
        status = SlotStatus.OCCUPIED;
        currentPlate = plate;
        reservedFor = "";
    }

    public void release() {
        status = SlotStatus.AVAILABLE;
        currentPlate = "";
    }

    public void reserve(String plate) throws SlotUnavailableException {
        if (status != SlotStatus.AVAILABLE) {
            throw new SlotUnavailableException("Only an available slot can be reserved.");
        }
        status = SlotStatus.RESERVED;
        reservedFor = plate;
    }

    public void cancelReservation() {
        if (status == SlotStatus.RESERVED) {
            status = SlotStatus.AVAILABLE;
            reservedFor = "";
        }
    }

    public void setMaintenance(boolean underMaintenance) throws SlotUnavailableException {
        if (underMaintenance) {
            if (status == SlotStatus.OCCUPIED) {
                throw new SlotUnavailableException("Cannot service an occupied slot.");
            }
            status = SlotStatus.MAINTENANCE;
            reservedFor = "";
        } else if (status == SlotStatus.MAINTENANCE) {
            status = SlotStatus.AVAILABLE;
        }
    }

    public boolean isAvailable() { return status == SlotStatus.AVAILABLE; }

    public String getId() { return id; }
    public int getFloor() { return floor; }
    public VehicleType getType() { return type; }
    public SlotStatus getStatus() { return status; }
    public String getCurrentPlate() { return currentPlate; }
    public String getReservedFor() { return reservedFor; }

    @Override
    public String toString() { return id + " (" + type.getLabel() + ")"; }
}
