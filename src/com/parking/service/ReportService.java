package com.parking.service;

import com.parking.model.Ticket;
import java.time.LocalDate;
import java.util.List;

/*
 * ReportService - tickets ki list se hisaab-kitab (totals) nikalta hai.
 * Reports page aur Dashboard isi se numbers lete hain.
 * Sirf CLOSED tickets (jinka check-out ho chuka) ki kamai gini jati hai.
 */
public class ReportService {

    private final ParkingService parking;

    public ReportService(ParkingService parking) {
        this.parking = parking;
    }

    // Ab tak ki total kamai
    public double totalRevenue() {
        double total = 0;
        for (Ticket t : parking.getTickets()) {
            if (!t.isActive()) {
                total += t.getFee();
            }
        }
        return total;
    }

    // Aaj ki kamai: jinka exit time aaj ki date ka hai
    public double todaysRevenue() {
        double total = 0;
        LocalDate today = LocalDate.now();
        for (Ticket t : parking.getTickets()) {
            if (!t.isActive() && t.getExitTime().toLocalDate().equals(today)) {
                total += t.getFee();
            }
        }
        return total;
    }

    // Kitne tickets complete ho chuke
    public int completedCount() {
        int count = 0;
        for (Ticket t : parking.getTickets()) {
            if (!t.isActive()) {
                count++;
            }
        }
        return count;
    }

    // Abhi kitni gaadiyan andar hain
    public int activeCount() {
        return parking.getTickets().size() - completedCount();
    }

    // Average fee = total kamai / complete tickets (0 se divide na ho isliye check)
    public double averageFee() {
        int done = completedCount();
        if (done == 0) {
            return 0;
        }
        return totalRevenue() / done;
    }
}
