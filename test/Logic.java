import com.parking.service.*;
import com.parking.model.*;
import com.parking.exception.*;
import java.nio.file.*;
import java.time.*;

public class Logic {
    static int pass = 0, fail = 0;
    static void check(String name, boolean ok) { System.out.println((ok ? "PASS " : "FAIL ") + name); if (ok) pass++; else fail++; }
    static boolean throwsEx(Class<?> c, ThrowingRunnable r) { try { r.run(); return false; } catch (Throwable t) { return c.isInstance(t); } }
    interface ThrowingRunnable { void run() throws Exception; }
    public static void main(String[] a) throws Exception {
        Path dir = Files.createTempDirectory("lt");
        Settings s = new Settings(dir);
        ParkingService ps = new ParkingService(dir, s);
        AuthService auth = new AuthService(dir);
        check("login admin ok", auth.login("admin", "admin123").canAdminister());
        check("login wrong pw rejected", throwsEx(AuthenticationException.class, () -> auth.login("admin", "bad")));
        check("login empty rejected", throwsEx(AuthenticationException.class, () -> auth.login("", "")));
        Ticket t = ps.checkIn("wb 02-ab 1234", VehicleType.CAR, "Test User", "9876543210", null, "admin");
        check("plate normalised", t.getPlate().equals("WB02AB1234"));
        check("slot occupied", ps.getSlot(t.getSlotId()).get().getStatus() == SlotStatus.OCCUPIED);
        check("duplicate vehicle rejected", throwsEx(DuplicateVehicleException.class, () -> ps.checkIn("WB02AB1234", VehicleType.CAR, "X Y", "9876543210", null, "admin")));
        check("bad plate rejected", throwsEx(InvalidInputException.class, () -> ps.checkIn("12345", VehicleType.CAR, "X Y", "9876543210", null, "admin")));
        check("bad phone rejected", throwsEx(InvalidInputException.class, () -> ps.checkIn("WB02AB9999", VehicleType.CAR, "X Y", "12345", null, "admin")));
        check("bad name rejected", throwsEx(InvalidInputException.class, () -> ps.checkIn("WB02AB9999", VehicleType.CAR, "1", "9876543210", null, "admin")));
        check("wrong-type preferred slot rejected", throwsEx(SlotUnavailableException.class, () -> ps.checkIn("WB02AB9998", VehicleType.CAR, "Xa Y", "9876543210", "G-B01", "admin")));
        check("fee within grace is 0", ps.quote(t).amount() == 0);
        Ticket done = ps.checkOut(t.getId(), "UPI");
        check("checkout frees slot", ps.getSlot(done.getSlotId()).get().isAvailable());
        check("checkout completes ticket", !done.isActive() && done.getPaymentMethod().equals("UPI"));
        check("checkout unknown rejected", throwsEx(RecordNotFoundException.class, () -> ps.checkOut("ZZ", "Cash")));
        // fee maths
        Settings st = new Settings(Files.createTempDirectory("fs"));
        var std = new com.parking.pricing.StandardPricing(st);
        check("fee 5 min = 0", std.calculate(VehicleType.CAR, Duration.ofMinutes(5)) == 0);
        check("fee 61 min = 2h*30=60", std.calculate(VehicleType.CAR, Duration.ofMinutes(61)) == 60);
        check("fee 30 min = 1h*30=30", std.calculate(VehicleType.CAR, Duration.ofMinutes(30)) == 30);
        check("daily cap 10h*30=300", std.calculate(VehicleType.CAR, Duration.ofHours(15)) == 300);
        check("weekend +20%", new com.parking.pricing.WeekendPricing(st).calculate(VehicleType.CAR, Duration.ofMinutes(30)) == 36);
        // fill the truck bays -> full
        int n = 0;
        while (ps.countAvailable(VehicleType.TRUCK) > 0) { ps.checkIn("MH12AB" + String.format("%04d", 1000 + n++), VehicleType.TRUCK, "Tr Ucker", "9876543210", null, "admin"); }
        check("lot full exception", throwsEx(ParkingFullException.class, () -> ps.checkIn("MH12ZZ9999", VehicleType.TRUCK, "Tr Ucker", "9876543210", null, "admin")));
        // reservation
        var free = ps.availableSlots(VehicleType.BIKE).get(0);
        ps.reserveSlot(free.getId(), "DL01AA0001");
        Ticket rt = ps.checkIn("DL01AA0001", VehicleType.BIKE, "Re Served", "9876543210", null, "admin");
        check("reserved vehicle gets its slot", rt.getSlotId().equals(free.getId()));
        // slot admin
        int before = ps.getSlots().size();
        ps.addSlots(3, VehicleType.CAR, 2);
        check("add slots", ps.getSlots().size() == before + 2 && ps.getSlot("F3-C01").isPresent());
        check("delete occupied rejected", throwsEx(SlotUnavailableException.class, () -> ps.deleteSlot(rt.getSlotId())));
        ps.deleteSlot("F3-C02");
        check("delete free slot", ps.getSlot("F3-C02").isEmpty());
        // persistence round trip
        ParkingService reload = new ParkingService(dir, s);
        check("persistence: tickets", reload.getAllTickets().size() == ps.getAllTickets().size());
        check("persistence: slot state", reload.getSlot(rt.getSlotId()).get().getStatus() == SlotStatus.OCCUPIED);
        // users
        auth.addUser("newguy", "New Guy", "secret1", Role.ATTENDANT);
        check("duplicate username rejected", throwsEx(InvalidInputException.class, () -> auth.addUser("newguy", "New Guy", "secret1", Role.ATTENDANT)));
        check("short password rejected", throwsEx(InvalidInputException.class, () -> auth.addUser("other", "Oth Er", "123", Role.ATTENDANT)));
        check("attendant cannot administer", !auth.login("newguy", "secret1").canAdminister());
        System.out.println(pass + " passed, " + fail + " failed");
        System.exit(fail == 0 ? 0 : 1);
    }
}
