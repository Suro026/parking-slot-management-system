package com.parking.ui.widgets;

import com.parking.model.ParkingSlot;
import com.parking.model.SlotStatus;
import com.parking.ui.Icons;
import com.parking.ui.Theme;
import com.parking.ui.Ui;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;
import javax.swing.JComponent;

/** One clickable parking bay on the slot map. */
public class SlotTile extends JComponent {

    private final ParkingSlot slot;
    private boolean hover;

    public SlotTile(ParkingSlot slot, Consumer<ParkingSlot> onClick) {
        this.slot = slot;
        setPreferredSize(new Dimension(150, 98));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setToolTipText(slot.getId() + " • " + slot.getType().getLabel() + " • " + slot.getStatus().getLabel());
        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
            @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
            @Override public void mouseClicked(MouseEvent e) { onClick.accept(slot); }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Ui.aa(g);
        int w = getWidth() - 6, h = getHeight() - 6, x = 3, y = 3;
        SlotStatus st = slot.getStatus();
        Color c = Theme.statusColor(st);
        g2.setColor(Theme.SURFACE);
        g2.fillRoundRect(x, y, w, h, 14, 14);
        if (st == SlotStatus.OCCUPIED || st == SlotStatus.RESERVED) {
            g2.setColor(Theme.statusSoft(st));
            g2.fillRoundRect(x, y, w, h, 14, 14);
        }
        g2.setColor(hover ? Ui.alpha(c, 230) : (st == SlotStatus.AVAILABLE ? Theme.BORDER : Ui.alpha(c, 110)));
        g2.setStroke(new java.awt.BasicStroke(hover ? 1.8f : 1f));
        g2.drawRoundRect(x, y, w, h, 14, 14);

        // status dot + id
        g2.setColor(c);
        g2.fillOval(x + 14, y + 16, 8, 8);
        g2.setFont(Theme.font(Font.BOLD, 14));
        g2.setColor(Theme.TEXT);
        g2.drawString(slot.getId(), x + 28, y + 25);

        // vehicle glyph
        Color ic = st == SlotStatus.MAINTENANCE ? Theme.MUTED : Theme.typeColor(slot.getType());
        Icons.paintVehicle(g2, slot.getType(), x + w - 50, y + 12, 38, 22, ic, st == SlotStatus.AVAILABLE || st == SlotStatus.MAINTENANCE ? Theme.SURFACE : Theme.statusSoft(st));

        // detail line
        g2.setFont(Theme.font(Font.PLAIN, 12));
        g2.setColor(Theme.MUTED);
        String line = switch (st) {
            case OCCUPIED -> slot.getCurrentPlate();
            case RESERVED -> "For " + slot.getReservedFor();
            case MAINTENANCE -> "Under service";
            case AVAILABLE -> slot.getType().getLabel() + " bay";
        };
        g2.drawString(line, x + 14, y + 52);

        // status badge
        String label = st.getLabel();
        g2.setFont(Theme.font(Font.BOLD, 10));
        int bw = g2.getFontMetrics().stringWidth(label) + 16;
        g2.setColor(Ui.alpha(c, 34));
        g2.fillRoundRect(x + 14, y + h - 28, bw, 18, 18, 18);
        g2.setColor(Theme.isDark() ? c : c.darker());
        g2.drawString(label, x + 22, y + h - 15);
        g2.dispose();
    }
}
