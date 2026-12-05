package com.parking.service;

import com.parking.exception.DuplicateVehicleException;
import com.parking.exception.InvalidInputException;
import com.parking.exception.ParkingException;
import com.parking.exception.ParkingFullException;
import com.parking.exception.RecordNotFoundException;
import com.parking.exception.SlotUnavailableException;
import com.parking.model.ParkingSlot;
import com.parking.model.SlotStatus;
import com.parking.model.Ticket;
import com.parking.model.Vehicle;
import com.parking.model.VehicleFactory;
import com.parking.model.VehicleType;
import com.parking.pricing.PricingFactory;
import com.parking.pricing.PricingStrategy;
import com.parking.storage.SlotRepository;
import com.parking.storage.TicketRepository;
import com.parking.util.Validator;
import java.io.IOException;
import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeSet;
import java.util.stream.Collectors;

/**
 * Core business logic: slot allocation, check-in / check-out, billing.
 * The UI listens for changes through {@link DataListener} (observer pattern).
 */
public class ParkingService {

    @FunctionalInterface
    public interface DataListener { void dataChanged(); }

    /** Immutable billing preview for a ticket. */
    public record Quote(double amount, String tariff, Duration parked, double hourlyRate) { }

    private final SlotRepository slotRepo;
    private final TicketRepository ticketRepo;
    private final Settings settings;
    private final List<ParkingSlot> slots = new ArrayList<>();
    private final List<Ticket> tickets = new ArrayList<>();
    private final List<DataListener> listeners = new ArrayList<>();

    public ParkingService(Path dataDir, Settings settings) {
        this.settings = settings;
        this.slotRepo = new SlotRepository(dataDir);
        this.ticketRepo = new TicketRepository(dataDir);
        boolean firstRun = !slotRepo.exists();
        try {
            slots.addAll(slotRepo.loadAll());
            tickets.addAll(ticketRepo.loadAll());
        } catch (IOException e) {
            System.err.println("Could not load parking data: " + e.getMessage());
        }
        if (firstRun || slots.isEmpty()) {
            DemoData.populate(slots, tickets, settings);
            persist();
        }
    }

    // ------------------------------------------------------------ listeners
    public void addListener(DataListener l) { listeners.add(l); }

    private void changed() {
        persist();
        for (DataListener l : new ArrayList<>(listeners)) l.dataChanged();
    }

    private void persist() {
        try {
            slotRepo.saveAll(slots);
            ticketRepo.saveAll(tickets);
        } catch (IOException e) {
            System.err.println("Could not save parking data: " + e.getMessage());
        }
    }

    // ---------------------------------------------------------------- reads
    public Settings getSettings() { return settings; }

    public List<ParkingSlot> getSlots() { return List.copyOf(slots); }

    public List<Ticket> getAllTickets() { return List.copyOf(tickets); }

    public List<Ticket> getActiveTickets() {
        return tickets.stream().filter(Ticket::isActive)
                .sorted(Comparator.comparing(Ticket::getEntryTime).reversed()).collect(Collectors.toList());
    }

    public List<Ticket> getCompletedTickets() {
        return tickets.stream().filter(t -> !t.isActive()).collect(Collectors.toList());
    }

    public List<Integer> getFloors() {
        return new ArrayList<>(slots.stream().map(ParkingSlot::getFloor).collect(Collectors.toCollection(TreeSet::new)));
    }

    public Optional<ParkingSlot> getSlot(String id) {
        return slots.stream().filter(s -> s.getId().equals(id)).findFirst();
    }

    public Map<SlotStatus, Long> countByStatus() {
        Map<SlotStatus, Long> m = new EnumMap<>(SlotStatus.class);
        for (SlotStatus st : SlotStatus.values()) m.put(st, 0L);
        slots.forEach(s -> m.merge(s.getStatus(), 1L, Long::sum));
        return m;
    }

    public long countAvailable(VehicleType type) {
        return slots.stream().filter(s -> s.getType() == type && s.isAvailable()).count();
    }

    public List<ParkingSlot> availableSlots(VehicleType type) {
        return slots.stream().filter(s -> s.getType() == type && s.isAvailable())
                .sorted(Comparator.comparingInt(ParkingSlot::getFloor).thenComparing(ParkingSlot::getId))
                .collect(Collectors.toList());
    }

    /** Overload 1: first free slot of a type. */
    public Optional<ParkingSlot> findAvailableSlot(VehicleType type) {
        return availableSlots(type).stream().findFirst();
    }

    /** Overload 2: prefers a slot reserved for this plate, then falls back to any free slot. */
    public Optional<ParkingSlot> findAvailableSlot(VehicleType type, String plate) {
        Optional<ParkingSlot> held = slots.stream()
                .filter(s -> s.getType() == type && s.getStatus() == SlotStatus.RESERVED
                        && s.getReservedFor().equalsIgnoreCase(plate))
                .findFirst();
        return held.isPresent() ? held : findAvailableSlot(type);
    }

    public Optional<Ticket> findActiveTicket(String query) {
        String q = query == null ? "" : query.trim().toUpperCase().replaceAll("[\\s-]", "");
        return tickets.stream().filter(Ticket::isActive)
                .filter(t -> t.getId().equalsIgnoreCase(q) || t.getPlate().equals(q))
                .findFirst();
    }

    // -------------------------------------------------------------- check-in
    public Ticket checkIn(String plateRaw, VehicleType type, String owner, String phone,
                          String preferredSlotId, String servedBy) throws ParkingException {
        String plate = Validator.plate(plateRaw);
        String ownerName = Validator.name(owner);
        String ph = Validator.phone(phone);
        if (type == null) throw new InvalidInputException("Choose a vehicle type.");
        if (findActiveTicket(plate).isPresent()) {
            throw new DuplicateVehicleException("Vehicle " + plate + " is already parked inside.");
        }

        ParkingSlot slot;
        if (preferredSlotId != null && !preferredSlotId.isBlank()) {
            slot = getSlot(preferredSlotId).orElseThrow(() -> new RecordNotFoundException("Slot not found."));
            if (slot.getType() != type) {
                throw new SlotUnavailableException("Slot " + slot.getId() + " is for " + slot.getType().getLabel() + " only.");
            }
        } else {
            slot = findAvailableSlot(type, plate)
                    .orElseThrow(() -> new ParkingFullException("No free slot for " + type.getLabel() + " right now."));
        }
        slot.occupy(plate);

        Vehicle vehicle = VehicleFactory.create(type, plate, ownerName, ph);
        Ticket ticket = new Ticket(nextTicketId(), vehicle, slot.getId(), LocalDateTime.now(), servedBy);
        tickets.add(ticket);
        changed();
        return ticket;
    }

    private String nextTicketId() {
        int max = tickets.stream().map(Ticket::getId)
                .mapToInt(id -> Integer.parseInt(id.substring(2))).max().orElse(0);
        return String.format("PK%05d", max + 1);
    }

    // ------------------------------------------------------------- check-out
    public Quote quote(Ticket t) {
        LocalDateTime now = LocalDateTime.now();
        PricingStrategy strategy = PricingFactory.forTime(now, settings);
        Duration d = Duration.between(t.getEntryTime(), now);
        return new Quote(strategy.calculate(t.getType(), d), strategy.getName(), d, settings.getRate(t.getType()));
    }

    public Ticket checkOut(String ticketId, String paymentMethod) throws ParkingException {
        Ticket t = findActiveTicket(ticketId)
                .orElseThrow(() -> new RecordNotFoundException("No parked vehicle matches '" + ticketId + "'."));
        Quote q = quote(t);
        t.complete(LocalDateTime.now(), q.amount(), paymentMethod);
        getSlot(t.getSlotId()).ifPresent(ParkingSlot::release);
        changed();
        return t;
    }

    // ------------------------------------------------------------ slot admin
    public List<ParkingSlot> addSlots(int floor, VehicleType type, int count) throws ParkingException {
        if (floor < 0 || floor > 20) throw new InvalidInputException("Floor must be between 0 and 20.");
        if (count < 1 || count > 50) throw new InvalidInputException("Add between 1 and 50 slots at a time.");
        String prefix = floorCode(floor) + "-" + type.getCode();
        int next = slots.stream().filter(s -> s.getId().startsWith(prefix))
                .mapToInt(s -> Integer.parseInt(s.getId().substring(prefix.length()))).max().orElse(0) + 1;
        List<ParkingSlot> added = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            added.add(new ParkingSlot(prefix + String.format("%02d", next + i), floor, type));
        }
        slots.addAll(added);
        slots.sort(Comparator.comparingInt(ParkingSlot::getFloor).thenComparing(ParkingSlot::getId));
        changed();
        return added;
    }

    public void deleteSlot(String id) throws ParkingException {
        ParkingSlot s = getSlot(id).orElseThrow(() -> new RecordNotFoundException("Slot not found."));
        if (s.getStatus() == SlotStatus.OCCUPIED) {
            throw new SlotUnavailableException("Cannot delete an occupied slot.");
        }
        slots.remove(s);
        changed();
    }

    public void reserveSlot(String id, String plateRaw) throws ParkingException {
        String plate = Validator.plate(plateRaw);
        ParkingSlot s = getSlot(id).orElseThrow(() -> new RecordNotFoundException("Slot not found."));
        s.reserve(plate);
        changed();
    }

    public void cancelReservation(String id) throws ParkingException {
        getSlot(id).orElseThrow(() -> new RecordNotFoundException("Slot not found.")).cancelReservation();
        changed();
    }

    public void setMaintenance(String id, boolean on) throws ParkingException {
        getSlot(id).orElseThrow(() -> new RecordNotFoundException("Slot not found.")).setMaintenance(on);
        changed();
    }

    public void settingsChanged() throws IOException {
        settings.save();
        for (DataListener l : new ArrayList<>(listeners)) l.dataChanged();
    }

    public static String floorCode(int floor) { return floor == 0 ? "G" : "F" + floor; }

    public static String floorName(int floor) { return floor == 0 ? "Ground Floor" : "Floor " + floor; }
}
