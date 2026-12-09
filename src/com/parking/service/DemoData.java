package com.parking.service;

import com.parking.model.ParkingSlot;
import com.parking.model.Ticket;
import com.parking.model.Vehicle;
import com.parking.model.VehicleFactory;
import com.parking.model.VehicleType;
import com.parking.pricing.PricingStrategy;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

/*
 * DemoData - pehli baar program chalne par demo data banata hai (FR-37).
 * Kyun: khaali program me kuch dikhta nahi, isliye 12 bay aur 6 purane (fictitious) tickets bana dete hain.
 * Ye sirf tab chalta hai jab data folder me slots.csv maujood na ho.
 */
public class DemoData {

    public static void fill(List<ParkingSlot> slots, List<Ticket> tickets, PricingStrategy pricing) {

        // Floor 1: 4 car + 3 bike bay
        for (int i = 1; i <= 4; i++) {
            slots.add(new ParkingSlot(String.format("F1-C%02d", i), 1, VehicleType.CAR));
        }
        for (int i = 1; i <= 3; i++) {
            slots.add(new ParkingSlot(String.format("F1-B%02d", i), 1, VehicleType.BIKE));
        }
        // Floor 2: 3 car + 2 truck bay
        for (int i = 1; i <= 3; i++) {
            slots.add(new ParkingSlot(String.format("F2-C%02d", i), 2, VehicleType.CAR));
        }
        for (int i = 1; i <= 2; i++) {
            slots.add(new ParkingSlot(String.format("F2-T%02d", i), 2, VehicleType.TRUCK));
        }

        // Purane tickets: {plate, type, owner, phone, slot, entry-din-pehle, ghante-ruka, payment}
        Object[][] old = {
                {"WB02AB1234", VehicleType.CAR, "Rahul Das", "9876543210", "F1-C01", 5, 3, "Cash"},
                {"WB06CD5678", VehicleType.BIKE, "Amit Roy", "9123456780", "F1-B01", 5, 2, "UPI"},
                {"MH12XY4321", VehicleType.CAR, "Neha Singh", "9988776655", "F1-C02", 4, 6, "Card"},
                {"WB74TK9001", VehicleType.TRUCK, "Kiran Das", "9345678901", "F2-T01", 3, 5, "Cash"},
                {"DL01AA0001", VehicleType.CAR, "Pooja Sen", "9012345678", "F2-C01", 2, 1, "UPI"},
                {"WB02BK7777", VehicleType.BIKE, "Sourav Paul", "9433112233", "F1-B02", 1, 4, "Cash"},
        };

        int number = 1;
        for (Object[] row : old) {
            VehicleType type = (VehicleType) row[1];
            Vehicle v = VehicleFactory.create(type, (String) row[0], (String) row[2], (String) row[3]);
            // entry: kuch din pehle subah 10 baje
            LocalDateTime entry = LocalDateTime.now().minusDays((Integer) row[5])
                    .withHour(10).withMinute(0).withSecond(0).withNano(0);
            LocalDateTime exit = entry.plusHours((Integer) row[6]);

            Ticket t = new Ticket(String.format("T%04d", number++), v, (String) row[4], entry, "attendant");
            double fee = pricing.calculate(type, Duration.between(entry, exit));
            t.close(exit, fee, (String) row[7]);
            tickets.add(t);
        }
    }
}
