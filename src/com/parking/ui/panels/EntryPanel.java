package com.parking.ui.panels;

import com.parking.exception.ParkingException;
import com.parking.model.ParkingSlot;
import com.parking.model.SlotStatus;
import com.parking.model.Ticket;
import com.parking.model.VehicleType;
import com.parking.ui.AppContext;
import com.parking.ui.BasePanel;
import com.parking.ui.Icons;
import com.parking.ui.Theme;
import com.parking.ui.TicketDialog;
import com.parking.ui.Ui;
import com.parking.ui.widgets.FancyButton;
import com.parking.ui.widgets.StyledCombo;
import com.parking.ui.widgets.StyledField;
import com.parking.ui.widgets.Toast;
import com.parking.util.Validator;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/** Vehicle check-in: validated form, slot allocation and ticket printing. */
public class EntryPanel extends BasePanel {

    private static final String AUTO = "Auto-assign nearest free bay";

    private final StyledField plate = new StyledField("e.g. WB02AB1234");
    private final StyledCombo<VehicleType> type = new StyledCombo<>();
    private final StyledField owner = new StyledField("Full name");
    private final StyledField phone = new StyledField("10-digit mobile number");
    private final StyledCombo<Object> slot = new StyledCombo<>();
    private final JLabel error = Ui.label(" ", 12, Font.PLAIN, Theme.DANGER);
    private final JPanel availability = Ui.clear(new GridLayout(0, 1, 0, 10));
    private boolean updating;
    private String pendingSlot;

    public EntryPanel(AppContext ctx) {
        super(ctx);
        add(pageHeader("Vehicle check-in", "Register an arriving vehicle and issue a parking ticket.", null), BorderLayout.NORTH);

        for (VehicleType t : VehicleType.values()) type.addItem(t);
        type.addActionListener(e -> { if (!updating) reloadSlots(); });
        plate.getDocument().addDocumentListener(new DocumentListener() {
            void check() {
                String raw = plate.getText().trim();
                try {
                    if (!raw.isEmpty()) Validator.plate(raw);
                    plate.setError(false);
                } catch (ParkingException ex) {
                    plate.setError(raw.length() >= 8);
                }
            }
            @Override public void insertUpdate(DocumentEvent e) { check(); }
            @Override public void removeUpdate(DocumentEvent e) { check(); }
            @Override public void changedUpdate(DocumentEvent e) { check(); }
        });

        JPanel form = Ui.clear(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.HORIZONTAL; c.weightx = 1; c.insets = new Insets(0, 6, 14, 6);
        c.gridy = 0; c.gridx = 0; form.add(fieldLabel("VEHICLE NUMBER"), c);
        c.gridx = 1; form.add(fieldLabel("VEHICLE TYPE"), c);
        c.gridy = 1; c.gridx = 0; form.add(plate, c);
        c.gridx = 1; form.add(type, c);
        c.gridy = 2; c.gridx = 0; form.add(fieldLabel("OWNER NAME"), c);
        c.gridx = 1; form.add(fieldLabel("MOBILE NUMBER"), c);
        c.gridy = 3; c.gridx = 0; form.add(owner, c);
        c.gridx = 1; form.add(phone, c);
        c.gridy = 4; c.gridx = 0; c.gridwidth = 2; form.add(fieldLabel("PARKING BAY"), c);
        c.gridy = 5; form.add(slot, c);
        c.gridy = 6; c.insets = new Insets(0, 8, 4, 6); form.add(error, c);
        FancyButton issue = new FancyButton("Issue ticket", Icons.nav("check", 16, Theme.PRIMARY_FG), FancyButton.Kind.PRIMARY);
        FancyButton clear = new FancyButton("Clear", FancyButton.Kind.GHOST);
        JPanel btns = Ui.clear(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btns.add(issue); btns.add(clear);
        c.gridy = 7; c.insets = new Insets(8, 0, 0, 6); form.add(btns, c);
        issue.addActionListener(e -> submit());
        clear.addActionListener(e -> clearForm());
        JPanel formWrap = Ui.clear(new BorderLayout());
        formWrap.add(form, BorderLayout.NORTH);

        JPanel left = card("Vehicle details", "All fields are validated before a ticket is issued.", formWrap);
        JPanel availWrap = Ui.clear(new BorderLayout());
        availWrap.add(availability, BorderLayout.NORTH);
        JPanel right = card("Live availability", "Free bays per category right now", availWrap);
        right.setPreferredSize(new Dimension(340, 0));

        JPanel row = Ui.clear(new BorderLayout(16, 0));
        row.add(left, BorderLayout.CENTER);
        row.add(right, BorderLayout.EAST);
        add(row, BorderLayout.CENTER);
    }

    /** Called when the user arrives from the slot map. */
    public void prefill(String slotId) { pendingSlot = slotId; }

    @Override
    public void refresh() {
        reloadSlots();
        availability.removeAll();
        for (VehicleType t : VehicleType.values()) {
            long free = ctx.parking().countAvailable(t);
            long total = ctx.parking().getSlots().stream().filter(s -> s.getType() == t).count();
            availability.add(new AvailabilityRow(t, free, total));
        }
        availability.revalidate();
        availability.repaint();
    }

    @Override
    public void onShow() {
        if (pendingSlot != null) {
            String id = pendingSlot;
            pendingSlot = null;
            ctx.parking().getSlot(id).ifPresent(s -> type.setSelectedItem(s.getType()));
            refresh();
            for (int i = 0; i < slot.getItemCount(); i++) {
                if (slot.getItemAt(i) instanceof ParkingSlot ps && ps.getId().equals(id)) { slot.setSelectedIndex(i); break; }
            }
        } else {
            refresh();
        }
        plate.requestFocusInWindow();
    }

    private void reloadSlots() {
        updating = true;
        Object keep = slot.getSelectedItem();
        slot.removeAllItems();
        slot.addItem(AUTO);
        VehicleType t = (VehicleType) type.getSelectedItem();
        if (t != null) {
            ctx.parking().getSlots().stream()
                    .filter(s -> s.getType() == t && (s.isAvailable() || s.getStatus() == SlotStatus.RESERVED))
                    .forEach(slot::addItem);
        }
        if (keep != null) slot.setSelectedItem(keep);
        updating = false;
    }

    private void submit() {
        error.setText(" ");
        String slotId = slot.getSelectedItem() instanceof ParkingSlot s ? s.getId() : null;
        try {
            Ticket t = ctx.parking().checkIn(plate.getText(), (VehicleType) type.getSelectedItem(),
                    owner.getText(), phone.getText(), slotId, ctx.user().getUsername());
            clearForm();
            ctx.toast("Ticket " + t.getId() + " issued for bay " + t.getSlotId() + ".", Toast.Kind.SUCCESS);
            TicketDialog.show(ctx.window(), t, false);
        } catch (ParkingException ex) {
            error.setText(ex.getMessage());
            ctx.toast(ex.getMessage(), Toast.Kind.ERROR);
        }
    }

    private void clearForm() {
        plate.setText(""); owner.setText(""); phone.setText("");
        slot.setSelectedIndex(0);
        error.setText(" ");
        plate.requestFocusInWindow();
    }

    /** One category row with a progress bar. */
    private static final class AvailabilityRow extends JComponent {
        private final VehicleType type;
        private final long free, total;

        AvailabilityRow(VehicleType type, long free, long total) {
            this.type = type; this.free = free; this.total = total;
            setPreferredSize(new Dimension(280, 64));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Ui.aa(g);
            int w = getWidth();
            Color c = Theme.typeColor(type);
            g2.setColor(Ui.alpha(c, 24));
            g2.fillRoundRect(0, 0, w, getHeight(), 16, 16);
            Icons.paintVehicle(g2, type, 14, 12, 44, 28, c.darker(), new Color(0xF3F4FB));
            g2.setFont(Theme.font(Font.BOLD, 14));
            g2.setColor(Theme.TEXT);
            g2.drawString(type.getLabel(), 72, 26);
            g2.setFont(Theme.font(Font.PLAIN, 12));
            g2.setColor(Theme.MUTED);
            String t = free + " free of " + total;
            g2.drawString(t, w - 14 - g2.getFontMetrics().stringWidth(t), 26);
            g2.setColor(Ui.alpha(c, 50));
            g2.fillRoundRect(72, 40, w - 86, 8, 8, 8);
            g2.setColor(free == 0 ? Theme.DANGER : c);
            g2.fillRoundRect(72, 40, total == 0 ? 0 : (int) ((w - 86) * (free / (double) total)), 8, 8, 8);
            g2.dispose();
        }
    }
}
