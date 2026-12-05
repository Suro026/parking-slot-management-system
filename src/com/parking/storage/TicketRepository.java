package com.parking.storage;

import com.parking.model.Ticket;
import com.parking.model.VehicleFactory;
import com.parking.model.VehicleType;
import java.nio.file.Path;
import java.time.LocalDateTime;

public class TicketRepository extends CsvRepository<Ticket> {

    public TicketRepository(Path dir) {
        super(dir.resolve("tickets.csv"),
                "id,plate,type,owner,phone,slotId,entryTime,exitTime,fee,payment,servedBy");
    }

    @Override
    protected String[] toFields(Ticket t) {
        return new String[]{t.getId(), t.getPlate(), t.getType().name(), t.getVehicle().getOwnerName(),
                t.getVehicle().getPhone(), t.getSlotId(), t.getEntryTime().toString(),
                t.getExitTime() == null ? "" : t.getExitTime().toString(),
                String.valueOf(t.getFee()), t.getPaymentMethod(), t.getServedBy()};
    }

    @Override
    protected Ticket fromFields(String[] f) {
        var vehicle = VehicleFactory.create(VehicleType.valueOf(f[2]), f[1], f[3], f[4]);
        LocalDateTime exit = f[7].isEmpty() ? null : LocalDateTime.parse(f[7]);
        return new Ticket(f[0], vehicle, f[5], LocalDateTime.parse(f[6]), exit,
                Double.parseDouble(f[8]), f[9], f[10]);
    }
}
