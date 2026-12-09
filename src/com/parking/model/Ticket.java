package com.parking.model;

import java.time.LocalDateTime;

/*
 * Ticket - ek gaadi ki ek visit ka record (entry se exit tak).
 * Check-in par ticket banta hai (exitTime khaali), check-out par fee aur exitTime bhar jaate hain.
 * Saved file: tickets.csv
 */
public class Ticket {

    private final String id;                 // ticket number, jaise T0001
    private final Vehicle vehicle;           // kaunsi gaadi (HAS-A relation: ticket ke andar vehicle hai)
    private final String slotId;             // kaunse bay me khadi hai
    private final LocalDateTime entryTime;   // andar aane ka time
    private final String servedBy;           // kis staff ne ticket kata (username)

    private LocalDateTime exitTime;          // bahar jaane ka time (abhi tak nahi gayi to null)
    private double fee;                      // total fee (check-out ke baad)
    private String paymentMethod;            // Cash / UPI / Card

    public Ticket(String id, Vehicle vehicle, String slotId, LocalDateTime entryTime, String servedBy) {
        this.id = id;
        this.vehicle = vehicle;
        this.slotId = slotId;
        this.entryTime = entryTime;
        this.servedBy = servedBy;
        this.exitTime = null;
        this.fee = 0;
        this.paymentMethod = "";
    }

    public String getId() { return id; }
    public Vehicle getVehicle() { return vehicle; }
    public String getSlotId() { return slotId; }
    public LocalDateTime getEntryTime() { return entryTime; }
    public String getServedBy() { return servedBy; }
    public LocalDateTime getExitTime() { return exitTime; }
    public double getFee() { return fee; }
    public String getPaymentMethod() { return paymentMethod; }

    // Gaadi abhi andar hai? (exitTime null matlab abhi bahar nahi gayi)
    public boolean isActive() {
        return exitTime == null;
    }

    // Check-out: ticket band karo aur fee + payment method save karo
    public void close(LocalDateTime exitTime, double fee, String paymentMethod) {
        this.exitTime = exitTime;
        this.fee = fee;
        this.paymentMethod = paymentMethod;
    }
}
