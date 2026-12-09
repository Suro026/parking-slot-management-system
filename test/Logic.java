import com.parking.exception.*;
import com.parking.model.*;
import com.parking.pricing.*;
import com.parking.service.*;
import com.parking.util.*;
import java.nio.file.*;
import java.time.*;

/*
 * Logic - chhota test program (JUnit ke bina). Har test ka actual output print karta hai.
 * Chalane ka tareeka: javac -cp out -d out-test test/Logic.java ; java -cp out;out-test Logic
 * Ye temporary data folder use karta hai, asli data/ ko nahi chhuta.
 */
public class Logic {
    static int pass = 0, fail = 0;

    static void check(String id, String what, String actual, String expected) {
        boolean ok = actual.equals(expected);
        if (ok) pass++; else fail++;
        System.out.println((ok ? "PASS " : "FAIL ") + id + " | " + what + " | actual=" + actual);
    }

    static String fee(VehicleType t, long minutes) {
        return String.valueOf((long) new StandardPricing().calculate(t, Duration.ofMinutes(minutes)));
    }

    // koi bhi exception aaye to uska class naam + message, nahi to OK
    static String tryCheckIn(ParkingService s, String plate, VehicleType t, String o, String p) {
        try { s.checkIn(plate, t, o, p, "attendant"); return "OK"; }
        catch (ParkingException e) { return e.getClass().getSimpleName() + ": " + e.getMessage(); }
    }

    public static void main(String[] a) throws Exception {
        Path dir = Files.createTempDirectory("psms");
        ParkingService s = new ParkingService(dir);
        AuthService auth = new AuthService(dir);

        // Positive
        check("TC01", "valid check-in", tryCheckIn(s, "WB02AB1234", VehicleType.CAR, "Rahul Das", "9876543210"), "OK");
        check("TC02", "login admin", auth.login("admin", "admin123").getRole(), "ADMIN");
        Ticket t = s.searchActive("WB02AB1234").get(0);
        Ticket done = s.checkOut(t.getId(), "Cash", t.getEntryTime().plusMinutes(150));
        check("TC03", "check-out 150 min car fee", String.valueOf((long) done.getFee()), "90");

        // Negative
        check("TC04", "bad plate", tryCheckIn(s, "12-ABC", VehicleType.CAR, "Rahul Das", "9876543210"),
                "InvalidInputException: Enter a valid plate number, e.g. WB02AB1234.");
        check("TC05", "bad phone", tryCheckIn(s, "WB02AB1235", VehicleType.CAR, "Rahul Das", "12345"),
                "InvalidInputException: Phone must be a 10-digit mobile number starting with 6-9.");
        check("TC06", "bad name", tryCheckIn(s, "WB02AB1236", VehicleType.CAR, "R4hul", "9876543210"),
                "InvalidInputException: Name must be 2-40 letters (spaces, . ' - allowed).");
        tryCheckIn(s, "WB06CD5678", VehicleType.BIKE, "Amit Roy", "9123456780");
        check("TC07", "duplicate vehicle", tryCheckIn(s, "WB06CD5678", VehicleType.BIKE, "Amit Roy", "9123456780"),
                "DuplicateVehicleException: Vehicle WB06CD5678 is already parked inside.");
        String r = "";
        for (int i = 0; i < 3; i++) tryCheckIn(s, "WB74TK900" + i, VehicleType.TRUCK, "Kiran Das", "9345678901");
        r = tryCheckIn(s, "WB74TK9009", VehicleType.TRUCK, "Kiran Das", "9345678901");
        check("TC08", "parking full (2 truck bays)", r, "ParkingFullException: No free slot for Truck right now.");
        String lg;
        try { auth.login("admin", "wrongpw"); lg = "OK"; } catch (AuthenticationException e) { lg = e.getMessage(); }
        check("TC09", "wrong password", lg, "Incorrect username or password.");
        String dl;
        try { s.deleteSlot("F1-B01"); dl = "OK"; } catch (ParkingException e) { dl = e.getMessage(); }
        check("TC10", "delete occupied bay", dl, "Cannot delete an occupied slot.");
        String lastAdmin;
        try { auth.deleteUser("admin", "attendant"); lastAdmin = "OK"; } catch (ParkingException e) { lastAdmin = e.getMessage(); }
        check("TC11", "delete last admin", lastAdmin, "The last administrator cannot be deleted.");
        String self;
        try { auth.deleteUser("admin", "admin"); self = "OK"; } catch (ParkingException e) { self = e.getMessage(); }
        check("TC12", "delete own account", self, "You cannot delete the account you are signed in with.");

        // Boundary (fee)
        check("TC13", "10 min grace", fee(VehicleType.CAR, 10), "0");
        check("TC14", "11 min -> 1 h", fee(VehicleType.CAR, 11), "30");
        check("TC15", "daily cap 10 h truck (12 h)", fee(VehicleType.TRUCK, 720), "600");
        check("TC16", "25 h bike = cap + 1 h", fee(VehicleType.BIKE, 1500), "165");

        // Integration
        ParkingService s2 = new ParkingService(dir);   // file se dobara load
        check("TC17", "data persists after restart (active tickets)", String.valueOf(s2.countOccupied()), String.valueOf(s.countOccupied()));
        String pw = PasswordHasher.hash("admin123");
        check("TC18", "password hash verify", String.valueOf(PasswordHasher.matches("admin123", pw) && !PasswordHasher.matches("x", pw)), "true");

        // System
        ReportService rep = new ReportService(s);
        check("TC19", "revenue counts only closed tickets", String.valueOf((long) rep.totalRevenue() >= 90), "true");
        s.addSlot(3, VehicleType.CAR);
        check("TC20", "add bay F3-C01", s.getSlot("F3-C01") != null ? "F3-C01" : "none", "F3-C01");

        System.out.println("TOTAL pass=" + pass + " fail=" + fail);
    }
}
