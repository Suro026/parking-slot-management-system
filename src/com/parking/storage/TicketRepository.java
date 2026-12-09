package com.parking.storage;

import com.parking.model.Ticket;
import com.parking.model.Vehicle;
import com.parking.model.VehicleFactory;
import com.parking.model.VehicleType;
import java.nio.file.Path;
import java.time.LocalDateTime;

/*
 * TicketRepository - tickets.csv file ka kaam.
 * Columns: id,plate,type,owner,phone,slotId,entryTime,exitTime,fee,payment,servedBy
 * Time ISO format me likha jata hai, jaise 2026-12-01T10:30. Exit time khaali ho to gaadi abhi andar hai.
 */
public class TicketRepository extends CsvRepository<Ticket> {

    public TicketRepository(Path dataFolder) {
        super(dataFolder.resolve("tickets.csv"),
                "id,plate,type,owner,phone,slotId,entryTime,exitTime,fee,payment,servedBy");
    }

    @Override
    protected String[] toFields(Ticket t) {
        Vehicle v = t.getVehicle();
        // exitTime null ho to khaali string likhenge
        String exit = (t.getExitTime() == null) ? "" : t.getExitTime().toString();
        return new String[]{
                t.getId(), v.getPlate(), v.getType().name(), v.getOwnerName(), v.getPhone(),
                t.getSlotId(), t.getEntryTime().toString(), exit,
                String.valueOf(t.getFee()), t.getPaymentMethod(), t.getServedBy()
        };
    }

    @Override
    protected Ticket fromFields(String[] f) {
        // pehle Vehicle banao (Factory se), phir Ticket
        Vehicle vehicle = VehicleFactory.create(VehicleType.valueOf(f[2]), f[1], f[3], f[4]);
        Ticket ticket = new Ticket(f[0], vehicle, f[5], LocalDateTime.parse(f[6]), f[10]);
        if (!f[7].isEmpty()) {                          // exit time bhara hai -> ticket band tha
            ticket.close(LocalDateTime.parse(f[7]), Double.parseDouble(f[8]), f[9]);
        }
        return ticket;
    }
}
