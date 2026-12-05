package com.parking.storage;

import com.parking.model.ParkingSlot;
import com.parking.model.SlotStatus;
import com.parking.model.VehicleType;
import java.nio.file.Path;

public class SlotRepository extends CsvRepository<ParkingSlot> {

    public SlotRepository(Path dir) {
        super(dir.resolve("slots.csv"), "id,floor,type,status,currentPlate,reservedFor");
    }

    @Override
    protected String[] toFields(ParkingSlot s) {
        return new String[]{s.getId(), String.valueOf(s.getFloor()), s.getType().name(),
                s.getStatus().name(), s.getCurrentPlate(), s.getReservedFor()};
    }

    @Override
    protected ParkingSlot fromFields(String[] f) {
        return new ParkingSlot(f[0], Integer.parseInt(f[1]), VehicleType.valueOf(f[2]),
                SlotStatus.valueOf(f[3]), f[4], f[5]);
    }
}
