package com.parking.model;

import java.time.Duration;
import java.time.LocalDateTime;

/** Parking ticket: created at check-in, completed at check-out. */
public class Ticket {

    private final String id;
    private final Vehicle vehicle;
    private final String slotId;
    private final LocalDateTime entryTime;
    private LocalDateTime exitTime;     // null while the vehicle is parked
    private double fee;
    private String paymentMethod = "";
    private String servedBy = "";

    public Ticket(String id, Vehicle vehicle, String slotId, LocalDateTime entryTime, String servedBy) {
        this.id = id;
        this.vehicle = vehicle;
        this.slotId = slotId;
        this.entryTime = entryTime;
        this.servedBy = servedBy;
    }

    public Ticket(String id, Vehicle vehicle, String slotId, LocalDateTime entryTime,
                  LocalDateTime exitTime, double fee, String paymentMethod, String servedBy) {
        this(id, vehicle, slotId, entryTime, servedBy);
        this.exitTime = exitTime;
        this.fee = fee;
        this.paymentMethod = paymentMethod;
    }

    public void complete(LocalDateTime exit, double fee, String paymentMethod) {
        this.exitTime = exit;
        this.fee = fee;
        this.paymentMethod = paymentMethod;
    }

    public boolean isActive() { return exitTime == null; }

    /** Duration so far (active) or total (completed). */
    public Duration getDuration() {
        return Duration.between(entryTime, exitTime == null ? LocalDateTime.now() : exitTime);
    }

    public String getId() { return id; }
    public Vehicle getVehicle() { return vehicle; }
    public String getPlate() { return vehicle.getPlateNumber(); }
    public VehicleType getType() { return vehicle.getType(); }
    public String getSlotId() { return slotId; }
    public LocalDateTime getEntryTime() { return entryTime; }
    public LocalDateTime getExitTime() { return exitTime; }
    public double getFee() { return fee; }
    public String getPaymentMethod() { return paymentMethod; }
    public String getServedBy() { return servedBy; }

    @Override
    public String toString() { return id + " " + vehicle.getPlateNumber(); }
}
