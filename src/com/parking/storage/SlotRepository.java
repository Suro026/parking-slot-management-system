package com.parking.storage;

import com.parking.model.ParkingSlot;
import com.parking.model.VehicleType;
import java.nio.file.Path;

/*
 * SlotRepository - slots.csv file ka kaam.
 * Columns: id,floor,type,occupied,currentPlate
 * Example line: F1-C01,1,CAR,true,WB02AB1234
 */
public class SlotRepository extends CsvRepository<ParkingSlot> {

    public SlotRepository(Path dataFolder) {
        super(dataFolder.resolve("slots.csv"), "id,floor,type,occupied,currentPlate");
    }

    // ParkingSlot object -> text columns
    @Override
    protected String[] toFields(ParkingSlot s) {
        return new String[]{
                s.getId(),
                String.valueOf(s.getFloor()),
                s.getType().name(),                    // enum ka naam, jaise CAR
                String.valueOf(s.isOccupied()),        // true / false
                s.getCurrentPlate()
        };
    }

    // text columns -> ParkingSlot object
    @Override
    protected ParkingSlot fromFields(String[] f) {
        ParkingSlot slot = new ParkingSlot(f[0], Integer.parseInt(f[1]), VehicleType.valueOf(f[2]));
        if (Boolean.parseBoolean(f[3])) {
            slot.occupy(f[4]);                         // file me bhara tha to wapas bhara mark karo
        }
        return slot;
    }
}
