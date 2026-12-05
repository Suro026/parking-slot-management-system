package com.parking.service;

import com.parking.model.ParkingSlot;
import com.parking.model.Ticket;
import com.parking.model.VehicleFactory;
import com.parking.model.VehicleType;
import com.parking.pricing.PricingFactory;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

/** Creates a realistic starter lot with two weeks of history on the very first run. */
final class DemoData {

    private static final String[] FIRST = {"Aarav", "Riya", "Soumik", "Priya", "Arjun", "Ananya", "Rahul", "Sneha",
            "Debjit", "Mitali", "Rohan", "Ishita", "Vikram", "Pooja", "Sayan", "Tania", "Amit", "Neha", "Kunal", "Rima"};
    private static final String[] LAST = {"Sharma", "Das", "Ghosh", "Banerjee", "Singh", "Mukherjee", "Roy", "Gupta",
            "Sen", "Patel", "Chatterjee", "Bose", "Mehta", "Dutta", "Nair"};
    private static final String[] STATES = {"WB", "WB", "WB", "DL", "MH", "KA", "UP", "BR"};
    private static final String[] PAY = {"Cash", "UPI", "Card", "UPI"};

    private DemoData() { }

    static void populate(List<ParkingSlot> slots, List<Ticket> tickets, Settings settings) {
        build(slots, 0, VehicleType.BIKE, 10);
        build(slots, 0, VehicleType.TRUCK, 4);
        build(slots, 1, VehicleType.CAR, 14);
        build(slots, 2, VehicleType.CAR, 10);
        build(slots, 2, VehicleType.EV, 4);

        Random rnd = new Random(2026);
        LocalDateTime now = LocalDateTime.now();

        // two weeks of completed history
        int seq = 1;
        for (int day = 14; day >= 1; day--) {
            int count = 8 + rnd.nextInt(10);
            for (int i = 0; i < count; i++) {
                VehicleType type = pickType(rnd);
                LocalDateTime in = now.minusDays(day).withHour(7 + rnd.nextInt(14)).withMinute(rnd.nextInt(60)).withSecond(0).withNano(0);
                LocalDateTime out = in.plusMinutes(25 + rnd.nextInt(420));
                ParkingSlot slot = pickSlot(slots, type, rnd);
                var v = VehicleFactory.create(type, plate(rnd), name(rnd), phone(rnd));
                double fee = PricingFactory.forTime(out, settings).calculate(type, Duration.between(in, out));
                tickets.add(new Ticket(String.format("PK%05d", seq++), v, slot.getId(), in, out, fee,
                        PAY[rnd.nextInt(PAY.length)], rnd.nextBoolean() ? "admin" : "attendant"));
            }
        }
        // today's completed
        for (int i = 0; i < 5; i++) {
            VehicleType type = pickType(rnd);
            LocalDateTime out = now.minusMinutes(10 + rnd.nextInt(180));
            LocalDateTime in = out.minusMinutes(30 + rnd.nextInt(240));
            if (in.toLocalDate().isBefore(now.toLocalDate())) in = now.toLocalDate().atStartOfDay().plusMinutes(5);
            if (!out.isAfter(in)) out = in.plusMinutes(45);
            ParkingSlot slot = pickSlot(slots, type, rnd);
            var v = VehicleFactory.create(type, plate(rnd), name(rnd), phone(rnd));
            double fee = PricingFactory.forTime(out, settings).calculate(type, Duration.between(in, out));
            tickets.add(new Ticket(String.format("PK%05d", seq++), v, slot.getId(), in, out, fee,
                    PAY[rnd.nextInt(PAY.length)], "attendant"));
        }
        // vehicles currently parked
        VehicleType[] live = {VehicleType.CAR, VehicleType.CAR, VehicleType.CAR, VehicleType.BIKE, VehicleType.BIKE,
                VehicleType.BIKE, VehicleType.EV, VehicleType.TRUCK, VehicleType.CAR, VehicleType.BIKE};
        for (VehicleType type : live) {
            List<ParkingSlot> free = slots.stream().filter(s -> s.getType() == type && s.isAvailable()).collect(Collectors.toList());
            if (free.isEmpty()) continue;
            ParkingSlot slot = free.get(rnd.nextInt(free.size()));
            var v = VehicleFactory.create(type, plate(rnd), name(rnd), phone(rnd));
            try {
                slot.occupy(v.getPlateNumber());
            } catch (Exception e) { continue; }
            tickets.add(new Ticket(String.format("PK%05d", seq++), v, slot.getId(),
                    now.minusMinutes(15 + rnd.nextInt(300)), "attendant"));
        }
        // one reserved, one under maintenance
        try {
            slots.stream().filter(s -> s.getType() == VehicleType.CAR && s.isAvailable()).skip(3).findFirst()
                    .ifPresent(s -> { try { s.reserve("WB02AB1234"); } catch (Exception ignored) { } });
            slots.stream().filter(s -> s.getType() == VehicleType.CAR && s.isAvailable()).skip(5).findFirst()
                    .ifPresent(s -> { try { s.setMaintenance(true); } catch (Exception ignored) { } });
        } catch (RuntimeException ignored) { }
    }

    private static void build(List<ParkingSlot> slots, int floor, VehicleType type, int count) {
        String prefix = ParkingService.floorCode(floor) + "-" + type.getCode();
        for (int i = 1; i <= count; i++) slots.add(new ParkingSlot(prefix + String.format("%02d", i), floor, type));
        slots.sort(Comparator.comparingInt(ParkingSlot::getFloor).thenComparing(ParkingSlot::getId));
    }

    private static VehicleType pickType(Random r) {
        int x = r.nextInt(100);
        return x < 45 ? VehicleType.CAR : x < 80 ? VehicleType.BIKE : x < 90 ? VehicleType.EV : VehicleType.TRUCK;
    }

    private static ParkingSlot pickSlot(List<ParkingSlot> slots, VehicleType t, Random r) {
        List<ParkingSlot> m = slots.stream().filter(s -> s.getType() == t).collect(Collectors.toList());
        return m.get(r.nextInt(m.size()));
    }

    private static String plate(Random r) {
        return STATES[r.nextInt(STATES.length)] + String.format("%02d", 1 + r.nextInt(98))
                + (char) ('A' + r.nextInt(26)) + (char) ('A' + r.nextInt(26)) + String.format("%04d", 1000 + r.nextInt(9000));
    }

    private static String name(Random r) { return FIRST[r.nextInt(FIRST.length)] + " " + LAST[r.nextInt(LAST.length)]; }

    private static String phone(Random r) { return (6 + r.nextInt(4)) + String.format("%09d", r.nextInt(1_000_000_000)); }
}
