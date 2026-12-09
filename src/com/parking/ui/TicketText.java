package com.parking.ui;

import com.parking.model.Ticket;
import com.parking.model.Vehicle;
import com.parking.util.Format;
import java.time.Duration;

/*
 * TicketText - ticket aur receipt ka text banata hai (popup me dikhane ke liye).
 * Check-in ke baad "ticket", check-out ke baad "receipt" dikhti hai. Dono yahin se text lete hain.
 */
public class TicketText {

    // Check-in ke baad dikhne wala ticket
    public static String ticket(Ticket t) {
        Vehicle v = t.getVehicle();
        return "PARKING TICKET\n"
                + "----------------------------\n"
                + "Ticket No : " + t.getId() + "\n"
                + "Vehicle   : " + v.getPlate() + " (" + v.getType().getLabel() + ", " + v.getWheels() + " wheels)\n"
                + "Owner     : " + v.getOwnerName() + "\n"
                + "Bay       : " + t.getSlotId() + "\n"
                + "Entry     : " + Format.time(t.getEntryTime()) + "\n"
                + "Issued by : " + t.getServedBy();
    }

    // Check-out ke baad dikhne wali receipt
    public static String receipt(Ticket t) {
        Vehicle v = t.getVehicle();
        Duration stay = Duration.between(t.getEntryTime(), t.getExitTime());
        long hours = stay.toHours();
        long minutes = stay.toMinutes() % 60;
        return "PARKING RECEIPT\n"
                + "----------------------------\n"
                + "Ticket No : " + t.getId() + "\n"
                + "Vehicle   : " + v.getPlate() + " (" + v.getType().getLabel() + ")\n"
                + "Entry     : " + Format.time(t.getEntryTime()) + "\n"
                + "Exit      : " + Format.time(t.getExitTime()) + "\n"
                + "Duration  : " + hours + " h " + minutes + " min\n"
                + "Fee       : " + Format.money(t.getFee()) + "\n"
                + "Paid by   : " + t.getPaymentMethod();
    }
}
