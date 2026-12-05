package com.parking.service;

import com.parking.model.Ticket;
import com.parking.model.VehicleType;
import java.time.LocalDate;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Read-only analytics over completed tickets (Collections + streams). */
public class ReportService {

    private final ParkingService parking;

    public ReportService(ParkingService parking) { this.parking = parking; }

    private List<Ticket> done() { return parking.getCompletedTickets(); }

    /** Revenue per day for the last {@code days} days, oldest first. */
    public Map<LocalDate, Double> revenueByDay(int days) {
        Map<LocalDate, Double> m = new LinkedHashMap<>();
        LocalDate today = LocalDate.now();
        for (int i = days - 1; i >= 0; i--) m.put(today.minusDays(i), 0.0);
        for (Ticket t : done()) m.computeIfPresent(t.getExitTime().toLocalDate(), (d, v) -> v + t.getFee());
        return m;
    }

    public double revenueOn(LocalDate d) {
        return done().stream().filter(t -> t.getExitTime().toLocalDate().equals(d)).mapToDouble(Ticket::getFee).sum();
    }

    public double totalRevenue() { return done().stream().mapToDouble(Ticket::getFee).sum(); }

    public double averageFee() { return done().stream().mapToDouble(Ticket::getFee).average().orElse(0); }

    public double averageMinutes() { return done().stream().mapToLong(t -> t.getDuration().toMinutes()).average().orElse(0); }

    public Map<VehicleType, Long> visitsByType() {
        Map<VehicleType, Long> m = new EnumMap<>(VehicleType.class);
        for (VehicleType t : VehicleType.values()) m.put(t, 0L);
        parking.getAllTickets().forEach(t -> m.merge(t.getType(), 1L, Long::sum));
        return m;
    }

    public Map<VehicleType, Double> revenueByType() {
        Map<VehicleType, Double> m = new EnumMap<>(VehicleType.class);
        for (VehicleType t : VehicleType.values()) m.put(t, 0.0);
        done().forEach(t -> m.merge(t.getType(), t.getFee(), Double::sum));
        return m;
    }

    /** Number of arrivals in each hour of the day (0-23). */
    public int[] arrivalsByHour() {
        int[] h = new int[24];
        parking.getAllTickets().forEach(t -> h[t.getEntryTime().getHour()]++);
        return h;
    }

    public Map<String, Long> paymentSplit() {
        return done().stream().collect(Collectors.groupingBy(Ticket::getPaymentMethod, LinkedHashMap::new, Collectors.counting()));
    }
}
