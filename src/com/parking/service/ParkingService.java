package com.parking.service;

import com.parking.exception.DuplicateVehicleException;
import com.parking.exception.InvalidInputException;
import com.parking.exception.ParkingException;
import com.parking.exception.ParkingFullException;
import com.parking.exception.RecordNotFoundException;
import com.parking.exception.SlotUnavailableException;
import com.parking.model.ParkingSlot;
import com.parking.model.Ticket;
import com.parking.model.Vehicle;
import com.parking.model.VehicleFactory;
import com.parking.model.VehicleType;
import com.parking.pricing.PricingStrategy;
import com.parking.pricing.StandardPricing;
import com.parking.storage.SlotRepository;
import com.parking.storage.TicketRepository;
import com.parking.util.Validator;
import java.io.IOException;
import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/*
 * ParkingService - PROJECT KA DIMAAG (main logic).
 * Sare rules yahin hain: check-in, check-out, fee, bay add/delete, counts.
 * Screen (UI) ka code is class ke methods ko bulata hai; UI me koi rule nahi likha.
 * Data memory me do lists me rehta hai (slots, tickets). Har badlav ke baad file me save kar dete hain.
 */
public class ParkingService {

    private final SlotRepository slotRepo;
    private final TicketRepository ticketRepo;

    private final List<ParkingSlot> slots;      // saare bay
    private final List<Ticket> tickets;         // saare tickets (active + purane)

    // STRATEGY: fee nikalne wala object. Interface type me rakha hai taaki baad me badal sake.
    private final PricingStrategy pricing = new StandardPricing();

    // Constructor: program shuru hote hi files se data load karta hai
    public ParkingService(Path dataFolder) throws IOException {
        this.slotRepo = new SlotRepository(dataFolder);
        this.ticketRepo = new TicketRepository(dataFolder);

        boolean firstRun = !slotRepo.exists();          // slots.csv nahi hai = pehli baar chal raha hai
        this.slots = slotRepo.loadAll();
        this.tickets = ticketRepo.loadAll();

        if (firstRun) {
            DemoData.fill(slots, tickets, pricing);     // demo bay aur kuch purane tickets bana do
            slotRepo.saveAll(slots);                    // seedha repository se save (constructor IOException throw karta hai)
            ticketRepo.saveAll(tickets);
        }
    }

    // ---------------------------------------------------------------- CHECK-IN

    /*
     * Gaadi andar aayi: details check karo, khaali bay dhundo, ticket banao.
     * Order important hai: pehle saari validation, tab jaake bay lena (taaki galat data par bay na bhare).
     */
    public Ticket checkIn(String plateRaw, VehicleType type, String owner, String phone, String servedBy)
            throws ParkingException {

        // Step 1: input validate karo (galat ho to yahin exception aa jayega)
        String plate = Validator.plate(plateRaw);
        String ownerName = Validator.name(owner);
        String phoneNo = Validator.phone(phone);
        if (type == null) {
            throw new InvalidInputException("Choose a vehicle type.");
        }

        // Step 2: gaadi pehle se andar to nahi?
        if (findActiveTicketByPlate(plate) != null) {
            throw new DuplicateVehicleException("Vehicle " + plate + " is already parked inside.");
        }

        // Step 3: sahi type ka khaali bay dhundo
        ParkingSlot slot = findFreeSlot(type);
        if (slot == null) {
            throw new ParkingFullException("No free slot for " + type.getLabel() + " right now.");
        }

        // Step 4: bay bhar do, vehicle aur ticket banao
        slot.occupy(plate);
        Vehicle vehicle = VehicleFactory.create(type, plate, ownerName, phoneNo);
        Ticket ticket = new Ticket(nextTicketId(), vehicle, slot.getId(), LocalDateTime.now(), servedBy);
        tickets.add(ticket);

        // Step 5: file me save
        saveAll();
        return ticket;
    }

    // Pehla khaali bay dhundo jo is type ka ho (simple loop)
    private ParkingSlot findFreeSlot(VehicleType type) {
        for (ParkingSlot s : slots) {
            if (!s.isOccupied() && s.getType() == type) {
                return s;
            }
        }
        return null;    // koi khaali nahi mila
    }

    // Is plate ka active (abhi andar wala) ticket dhundo
    private Ticket findActiveTicketByPlate(String plate) {
        for (Ticket t : tickets) {
            if (t.isActive() && t.getVehicle().getPlate().equals(plate)) {
                return t;
            }
        }
        return null;
    }

    // Naya ticket number: sabse bada number + 1 (T0001, T0002...). Purane number dobara use nahi hote.
    private String nextTicketId() {
        int max = 0;
        for (Ticket t : tickets) {
            int number = Integer.parseInt(t.getId().substring(1));   // "T0005" -> 5
            if (number > max) {
                max = number;
            }
        }
        return String.format("T%04d", max + 1);
    }

    // ---------------------------------------------------------------- CHECK-OUT

    // Abhi andar wali gaadiyon me se dhundo (plate ya ticket number ka kuch hissa likhne par)
    public List<Ticket> searchActive(String text) {
        String q = text.trim().toUpperCase().replace(" ", "").replace("-", "");
        List<Ticket> result = new ArrayList<>();
        for (Ticket t : tickets) {
            if (!t.isActive()) {
                continue;
            }
            if (t.getVehicle().getPlate().contains(q) || t.getId().contains(q)) {
                result.add(t);
            }
        }
        return result;
    }

    // Abhi tak ka fee (screen par live dikhane ke liye)
    public double calculateFee(Ticket ticket, LocalDateTime now) {
        Duration parked = Duration.between(ticket.getEntryTime(), now);
        return pricing.calculate(ticket.getVehicle().getType(), parked);
    }

    // OVERLOADING: same naam, alag parameters. Ye wala "abhi ke time" par check-out karta hai.
    public Ticket checkOut(String ticketId, String paymentMethod) throws ParkingException {
        return checkOut(ticketId, paymentMethod, LocalDateTime.now());
    }

    // Ye wala exit time bhi leta hai (testing me fixed time dene ke kaam aata hai)
    public Ticket checkOut(String ticketId, String paymentMethod, LocalDateTime exitTime)
            throws ParkingException {

        // Step 1: ticket dhundo (active hona chahiye)
        Ticket ticket = null;
        for (Ticket t : tickets) {
            if (t.getId().equals(ticketId) && t.isActive()) {
                ticket = t;
            }
        }
        if (ticket == null) {
            throw new RecordNotFoundException("No parked vehicle matches '" + ticketId + "'.");
        }
        if (paymentMethod == null || paymentMethod.isEmpty()) {
            throw new InvalidInputException("Choose a payment method.");
        }

        // Step 2: fee nikalo aur ticket band karo
        double fee = calculateFee(ticket, exitTime);
        ticket.close(exitTime, fee, paymentMethod);

        // Step 3: bay khaali karo
        ParkingSlot slot = getSlot(ticket.getSlotId());
        if (slot != null) {
            slot.release();
        }

        saveAll();
        return ticket;
    }

    // ---------------------------------------------------------------- BAY MANAGEMENT (admin)

    // Naya bay jodo. Id ban jata hai: F + floor + - + type ka letter + number (F1-C05)
    public ParkingSlot addSlot(int floor, VehicleType type) throws ParkingException {
        if (floor < 0 || floor > 20) {
            throw new InvalidInputException("Floor must be between 0 and 20.");
        }
        String prefix = "F" + floor + "-" + type.name().charAt(0);   // C, B ya T
        int number = 1;
        String id = String.format("%s%02d", prefix, number);
        while (getSlot(id) != null) {                                // jab tak id le li gayi hai, number badhao
            number++;
            id = String.format("%s%02d", prefix, number);
        }
        ParkingSlot slot = new ParkingSlot(id, floor, type);
        slots.add(slot);
        saveAll();
        return slot;
    }

    // Bay delete karo, par bhara hua bay delete nahi ho sakta
    public void deleteSlot(String id) throws ParkingException {
        ParkingSlot slot = getSlot(id);
        if (slot == null) {
            throw new RecordNotFoundException("Slot not found.");
        }
        if (slot.isOccupied()) {
            throw new SlotUnavailableException("Cannot delete an occupied slot.");
        }
        slots.remove(slot);
        saveAll();
    }

    public ParkingSlot getSlot(String id) {
        for (ParkingSlot s : slots) {
            if (s.getId().equals(id)) {
                return s;
            }
        }
        return null;
    }

    // ---------------------------------------------------------------- COUNTS AUR LISTS

    public int countTotal(VehicleType type) {
        int count = 0;
        for (ParkingSlot s : slots) {
            if (s.getType() == type) {
                count++;
            }
        }
        return count;
    }

    public int countFree(VehicleType type) {
        int count = 0;
        for (ParkingSlot s : slots) {
            if (!s.isOccupied() && s.getType() == type) {
                count++;
            }
        }
        return count;
    }

    public int countOccupied() {
        int count = 0;
        for (ParkingSlot s : slots) {
            if (s.isOccupied()) {
                count++;
            }
        }
        return count;
    }

    // Copy bhej rahe hain taaki bahar wala code asli list me chhed-chhad na kar sake
    public List<ParkingSlot> getSlots() {
        return new ArrayList<>(slots);
    }

    public List<Ticket> getTickets() {
        return new ArrayList<>(tickets);
    }

    // ---------------------------------------------------------------- FILE SAVE

    private void saveAll() throws ParkingException {
        try {
            slotRepo.saveAll(slots);
            ticketRepo.saveAll(tickets);
        } catch (IOException e) {
            throw new ParkingException("Could not save data: " + e.getMessage());
        }
    }
}
