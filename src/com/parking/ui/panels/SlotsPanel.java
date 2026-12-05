package com.parking.ui.panels;

import com.parking.exception.ParkingException;
import com.parking.model.ParkingSlot;
import com.parking.model.SlotStatus;
import com.parking.model.Ticket;
import com.parking.model.VehicleType;
import com.parking.service.ParkingService;
import com.parking.ui.AppContext;
import com.parking.ui.BasePanel;
import com.parking.ui.Dialogs;
import com.parking.ui.Icons;
import com.parking.ui.Theme;
import com.parking.ui.Ui;
import com.parking.ui.widgets.FancyButton;
import com.parking.ui.widgets.SlotTile;
import com.parking.ui.widgets.StyledCombo;
import com.parking.ui.widgets.StyledField;
import com.parking.ui.widgets.Toast;
import com.parking.util.Format;
import com.parking.util.Validator;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javax.swing.BoxLayout;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

/** Floor-by-floor slot map with filters, per-slot actions and (admin) bulk slot creation. */
public class SlotsPanel extends BasePanel {

    private final StyledCombo<Object> floorBox = new StyledCombo<>();
    private final StyledCombo<Object> typeBox = new StyledCombo<>();
    private final StyledCombo<Object> statusBox = new StyledCombo<>();
    private final List<JPanel> grids = new ArrayList<>();
    private final JPanel content;
    private final JPanel scrollHost;
    private boolean updatingFilters;

    public SlotsPanel(AppContext ctx) {
        super(ctx);
        FancyButton add = new FancyButton("Add slots", Icons.nav("plus", 16, Theme.PRIMARY_FG), FancyButton.Kind.PRIMARY);
        add.setVisible(ctx.user().canAdminister());
        add.addActionListener(e -> addSlotsDialog());
        add(pageHeader("Slot map", "Every bay across all floors, live.", add), BorderLayout.NORTH);

        JPanel filters = Ui.clear(new FlowLayout(FlowLayout.LEFT, 12, 0));
        filters.setBorder(new EmptyBorder(0, 0, 10, 0));
        for (StyledCombo<Object> b : List.of(floorBox, typeBox, statusBox)) {
            b.setPreferredSize(new Dimension(190, 42));
            b.addActionListener(e -> { if (!updatingFilters) rebuild(); });
        }
        filters.add(floorBox); filters.add(typeBox); filters.add(statusBox);

        content = new ScrollableColumn();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);
        scrollHost = Ui.clear(new BorderLayout());
        scrollHost.add(filters, BorderLayout.NORTH);
        scrollHost.add(Ui.scroll(content), BorderLayout.CENTER);
        add(scrollHost, BorderLayout.CENTER);

        content.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override public void componentResized(java.awt.event.ComponentEvent e) { updateColumns(); }
        });
    }

    private void updateColumns() {
        int cols = Math.max(1, (content.getWidth() - 10) / 172);
        for (JPanel g : grids) {
            GridLayout gl = (GridLayout) g.getLayout();
            if (gl.getColumns() != cols) { gl.setColumns(cols); g.revalidate(); }
        }
    }

    @Override
    public void refresh() {
        updatingFilters = true;
        Object f = floorBox.getSelectedItem(), t = typeBox.getSelectedItem(), s = statusBox.getSelectedItem();
        floorBox.removeAllItems();
        floorBox.addItem("All floors");
        for (int fl : ctx.parking().getFloors()) floorBox.addItem(ParkingService.floorName(fl));
        typeBox.removeAllItems();
        typeBox.addItem("All vehicle types");
        for (VehicleType v : VehicleType.values()) typeBox.addItem(v);
        statusBox.removeAllItems();
        statusBox.addItem("All statuses");
        for (SlotStatus st : SlotStatus.values()) statusBox.addItem(st);
        if (f != null) floorBox.setSelectedItem(f);
        if (t != null) typeBox.setSelectedItem(t);
        if (s != null) statusBox.setSelectedItem(s);
        updatingFilters = false;
        rebuild();
    }

    private void rebuild() {
        content.removeAll();
        grids.clear();
        ParkingService ps = ctx.parking();
        Object ft = typeBox.getSelectedItem(), fs = statusBox.getSelectedItem();
        int shown = 0;
        for (int floor : ps.getFloors()) {
            if (floorBox.getSelectedItem() != null && !"All floors".equals(floorBox.getSelectedItem())
                    && !ParkingService.floorName(floor).equals(floorBox.getSelectedItem())) continue;
            List<ParkingSlot> list = ps.getSlots().stream()
                    .filter(s -> s.getFloor() == floor)
                    .filter(s -> !(ft instanceof VehicleType vt) || s.getType() == vt)
                    .filter(s -> !(fs instanceof SlotStatus ss) || s.getStatus() == ss)
                    .toList();
            if (list.isEmpty()) continue;
            long freeCount = list.stream().filter(ParkingSlot::isAvailable).count();
            JPanel head = Ui.clear(new BorderLayout());
            head.setBorder(new EmptyBorder(10, 4, 8, 0));
            head.add(Ui.label(ParkingService.floorName(floor), 17, Font.BOLD, Theme.TEXT), BorderLayout.WEST);
            head.add(Ui.label(list.size() + " bays  •  " + freeCount + " free", 13, Font.PLAIN, Theme.MUTED), BorderLayout.EAST);
            head.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
            head.setAlignmentX(0f);
            content.add(head);

            JPanel grid = Ui.clear(new GridLayout(0, 5, 12, 12));
            for (ParkingSlot s : list) grid.add(new SlotTile(s, this::openSlot));
            grids.add(grid);
            JPanel wrap = Ui.clear(new BorderLayout());
            wrap.add(grid, BorderLayout.NORTH);
            wrap.setAlignmentX(0f);
            content.add(wrap);
            shown += list.size();
        }
        if (shown == 0) {
            JPanel empty = Ui.clear(new BorderLayout());
            empty.setBorder(new EmptyBorder(60, 0, 0, 0));
            empty.add(Ui.label("No slots match these filters.", 15, Font.PLAIN, Theme.MUTED), BorderLayout.CENTER);
            ((javax.swing.JLabel) empty.getComponent(0)).setHorizontalAlignment(SwingConstants.CENTER);
            content.add(empty);
        }
        updateColumns();
        content.revalidate();
        content.repaint();
    }

    // ------------------------------------------------------------ slot popup
    private void openSlot(ParkingSlot slot) {
        ParkingService ps = ctx.parking();
        JPanel body = new JPanel(new BorderLayout(0, 14)) {
            @Override public Dimension getPreferredSize() {
                Dimension d = super.getPreferredSize();
                return new Dimension(Math.max(d.width, 400), d.height);
            }
        };
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(14, 16, 12, 16));

        JPanel head = Ui.clear(new BorderLayout(14, 0));
        head.add(new javax.swing.JLabel(Icons.vehicle(slot.getType(), 64, 40, Theme.statusColor(slot.getStatus()).darker(), Theme.SURFACE)),
                BorderLayout.WEST);
        JPanel t = Ui.clear(new GridLayout(2, 1));
        t.add(Ui.label("Slot " + slot.getId(), 20, Font.BOLD, Theme.TEXT));
        t.add(Ui.label(ParkingService.floorName(slot.getFloor()) + "  •  " + slot.getType().getLabel() + " bay", 13, Font.PLAIN, Theme.MUTED));
        head.add(t, BorderLayout.CENTER);
        body.add(head, BorderLayout.NORTH);

        JPanel info = Ui.clear(new GridLayout(0, 1, 0, 6));
        info.add(infoRow("Status", slot.getStatus().getLabel()));
        if (slot.getStatus() == SlotStatus.OCCUPIED) {
            Optional<Ticket> tk = ps.findActiveTicket(slot.getCurrentPlate());
            info.add(infoRow("Vehicle", slot.getCurrentPlate()));
            tk.ifPresent(x -> {
                info.add(infoRow("Owner", x.getVehicle().getOwnerName()));
                info.add(infoRow("Since", Format.dateTime(x.getEntryTime())));
                info.add(infoRow("Fee so far", Format.money(ps.quote(x).amount())));
            });
        } else if (slot.getStatus() == SlotStatus.RESERVED) {
            info.add(infoRow("Held for", slot.getReservedFor()));
        }
        body.add(info, BorderLayout.CENTER);

        JPanel btns = Ui.clear(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JDialog[] holder = new JDialog[1];
        FancyButton close = new FancyButton("Close", FancyButton.Kind.GHOST);
        close.addActionListener(e -> holder[0].dispose());
        btns.add(close);
        switch (slot.getStatus()) {
            case AVAILABLE -> {
                FancyButton in = new FancyButton("Check-in here", FancyButton.Kind.PRIMARY);
                in.addActionListener(e -> { holder[0].dispose(); ctx.goEntry(slot.getId()); });
                FancyButton res = new FancyButton("Reserve", FancyButton.Kind.SOFT);
                res.addActionListener(e -> { holder[0].dispose(); reserve(slot); });
                FancyButton mt = new FancyButton("Maintenance", FancyButton.Kind.GHOST);
                mt.addActionListener(e -> { holder[0].dispose(); run(() -> ps.setMaintenance(slot.getId(), true), "Slot marked for maintenance."); });
                btns.add(mt); btns.add(res); btns.add(in);
            }
            case OCCUPIED -> {
                FancyButton out = new FancyButton("Go to check-out", FancyButton.Kind.PRIMARY);
                out.addActionListener(e -> {
                    holder[0].dispose();
                    ps.findActiveTicket(slot.getCurrentPlate()).ifPresent(x -> ctx.goExit(x.getId()));
                });
                btns.add(out);
            }
            case RESERVED -> {
                FancyButton cancel = new FancyButton("Cancel reservation", FancyButton.Kind.DANGER);
                cancel.addActionListener(e -> { holder[0].dispose(); run(() -> ps.cancelReservation(slot.getId()), "Reservation cancelled."); });
                FancyButton in = new FancyButton("Check-in", FancyButton.Kind.PRIMARY);
                in.addActionListener(e -> { holder[0].dispose(); ctx.goEntry(slot.getId()); });
                btns.add(cancel); btns.add(in);
            }
            case MAINTENANCE -> {
                FancyButton ok = new FancyButton("Mark available", FancyButton.Kind.SUCCESS);
                ok.addActionListener(e -> { holder[0].dispose(); run(() -> ps.setMaintenance(slot.getId(), false), "Slot is available again."); });
                btns.add(ok);
            }
        }
        if (ctx.user().canAdminister() && slot.getStatus() != SlotStatus.OCCUPIED) {
            FancyButton del = new FancyButton("Delete", FancyButton.Kind.DANGER);
            del.addActionListener(e -> {
                holder[0].dispose();
                if (Dialogs.confirm(ctx.window(), "Delete slot " + slot.getId() + "?", "This removes the bay permanently.", "Delete", true)) {
                    run(() -> ps.deleteSlot(slot.getId()), "Slot deleted.");
                }
            });
            btns.add(del, 0);
        }
        body.add(btns, BorderLayout.SOUTH);
        holder[0] = Dialogs.modal(ctx.window(), body);
        Dialogs.show(holder[0], ctx.window());
    }

    private JPanel infoRow(String k, String v) {
        JPanel r = Ui.clear(new BorderLayout());
        r.add(Ui.label(k, 13, Font.PLAIN, Theme.MUTED), BorderLayout.WEST);
        r.add(Ui.label(v, 13, Font.BOLD, Theme.TEXT), BorderLayout.EAST);
        return r;
    }

    private void reserve(ParkingSlot slot) {
        String plate = Dialogs.prompt(ctx.window(), "Reserve " + slot.getId(),
                "Enter the vehicle number this bay should be held for.", "e.g. WB02AB1234", "Reserve");
        if (plate == null) return;
        run(() -> ctx.parking().reserveSlot(slot.getId(), plate), "Slot reserved for " + Validator.normalizePlate(plate) + ".");
    }

    @FunctionalInterface private interface Action { void run() throws ParkingException; }

    private void run(Action a, String okMsg) {
        try {
            a.run();
            ctx.toast(okMsg, Toast.Kind.SUCCESS);
        } catch (ParkingException ex) {
            ctx.toast(ex.getMessage(), Toast.Kind.ERROR);
        }
    }

    private void addSlotsDialog() {
        JPanel body = Ui.clear(new GridBagLayout());
        body.setBorder(new EmptyBorder(14, 16, 12, 16));
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.HORIZONTAL; c.weightx = 1; c.gridx = 0; c.insets = new Insets(0, 0, 10, 0);
        c.gridy = 0; body.add(Ui.label("Add parking slots", 20, Font.BOLD, Theme.TEXT), c);
        StyledField floor = new StyledField("0 = ground floor");
        floor.setText("1");
        StyledCombo<VehicleType> type = new StyledCombo<>();
        for (VehicleType v : VehicleType.values()) type.addItem(v);
        StyledField count = new StyledField("How many?");
        count.setText("5");
        c.gridy = 1; body.add(fieldLabel("FLOOR NUMBER"), c);
        c.gridy = 2; body.add(floor, c);
        c.gridy = 3; body.add(fieldLabel("VEHICLE TYPE"), c);
        c.gridy = 4; body.add(type, c);
        c.gridy = 5; body.add(fieldLabel("NUMBER OF SLOTS"), c);
        c.gridy = 6; body.add(count, c);
        FancyButton cancel = new FancyButton("Cancel", FancyButton.Kind.GHOST);
        FancyButton ok = new FancyButton("Create slots", FancyButton.Kind.PRIMARY);
        JPanel btns = Ui.clear(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btns.add(cancel); btns.add(ok);
        c.gridy = 7; c.insets = new Insets(10, 0, 0, 0); body.add(btns, c);
        body.setPreferredSize(new Dimension(360, 400));
        JDialog d = Dialogs.modal(ctx.window(), body);
        cancel.addActionListener(e -> d.dispose());
        ok.addActionListener(e -> {
            try {
                int fl = Validator.number(floor.getText(), 0, 20, "Floor");
                int n = Validator.number(count.getText(), 1, 50, "Count");
                List<ParkingSlot> added = ctx.parking().addSlots(fl, (VehicleType) type.getSelectedItem(), n);
                d.dispose();
                ctx.toast(added.size() + " slots added on " + ParkingService.floorName(fl) + ".", Toast.Kind.SUCCESS);
            } catch (ParkingException ex) {
                ctx.toast(ex.getMessage(), Toast.Kind.ERROR);
            }
        });
        Dialogs.show(d, ctx.window());
    }

    /** Vertical stack that always matches the viewport width. */
    private static final class ScrollableColumn extends JPanel implements Scrollable {
        @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        @Override public int getScrollableUnitIncrement(java.awt.Rectangle r, int o, int d) { return 24; }
        @Override public int getScrollableBlockIncrement(java.awt.Rectangle r, int o, int d) { return 160; }
        @Override public boolean getScrollableTracksViewportWidth() { return true; }
        @Override public boolean getScrollableTracksViewportHeight() { return false; }
    }
}
