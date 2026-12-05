package com.parking.ui;

import com.parking.model.Ticket;
import com.parking.ui.widgets.FancyButton;
import com.parking.util.Format;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

/** Printed-ticket style pop-up used for both entry tickets and exit receipts. */
public final class TicketDialog {

    private TicketDialog() { }

    public static void show(Window owner, Ticket t, boolean receipt) {
        JPanel body = Ui.clear(new BorderLayout());

        JPanel header = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = Ui.aa(g);
                g2.setPaint(new GradientPaint(0, 0, new Color(0x18181B), getWidth(), getHeight(),
                        receipt ? new Color(0x065F46) : new Color(0x4338CA)));
                g2.fillRoundRect(0, 0, getWidth(), getHeight() + 30, 20, 20);
                g2.setColor(new Color(255, 255, 255, 40));
                g2.fillOval(getWidth() - 90, -40, 150, 150);
                g2.setColor(Color.WHITE);
                g2.setFont(Theme.font(Font.BOLD, 12));
                g2.drawString(receipt ? "PAYMENT RECEIPT" : "PARKING TICKET", 24, 30);
                g2.setFont(Theme.font(Font.BOLD, 30));
                g2.drawString(t.getPlate(), 24, 70);
                g2.setFont(Theme.font(Font.PLAIN, 13));
                g2.setColor(new Color(255, 255, 255, 220));
                g2.drawString(t.getVehicle().describe(), 24, 92);
                g2.dispose();
            }
        };
        header.setOpaque(false);
        header.setPreferredSize(new Dimension(380, 108));
        body.add(header, BorderLayout.NORTH);

        JPanel rows = Ui.clear(new GridBagLayout());
        rows.setBorder(new EmptyBorder(16, 24, 6, 24));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 0, 5, 0);
        c.gridy = 0;
        addRow(rows, c, "Ticket No.", t.getId(), false);
        addRow(rows, c, "Slot", t.getSlotId(), true);
        addRow(rows, c, "Owner", t.getVehicle().getOwnerName(), false);
        addRow(rows, c, "Entry", Format.dateTime(t.getEntryTime()), false);
        if (receipt) {
            addRow(rows, c, "Exit", Format.dateTime(t.getExitTime()), false);
            addRow(rows, c, "Duration", Format.duration(t.getDuration()), false);
            addRow(rows, c, "Paid via", t.getPaymentMethod(), false);
            addRow(rows, c, "Amount", Format.money(t.getFee()), true);
        } else {
            addRow(rows, c, "Issued by", t.getServedBy(), false);
        }
        JPanel mid = Ui.clear(new BorderLayout());
        mid.add(rows, BorderLayout.CENTER);
        mid.add(new JComponent() {
            { setPreferredSize(new Dimension(380, 64)); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = Ui.aa(g);
                g2.setColor(Theme.BORDER);
                g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10, new float[]{6, 6}, 0));
                g2.drawLine(20, 4, getWidth() - 20, 4);
                // pseudo barcode derived from the ticket id
                g2.setColor(Theme.TEXT);
                int x = 24; long seed = t.getId().hashCode();
                java.util.Random r = new java.util.Random(seed);
                while (x < getWidth() - 24) {
                    int bw = 1 + r.nextInt(3);
                    g2.fillRect(x, 16, bw, 34);
                    x += bw + 1 + r.nextInt(3);
                }
                g2.dispose();
            }
        }, BorderLayout.SOUTH);
        body.add(mid, BorderLayout.CENTER);

        FancyButton close = new FancyButton("Done", receipt ? FancyButton.Kind.SUCCESS : FancyButton.Kind.PRIMARY);
        JPanel btn = Ui.clear(new FlowLayout(FlowLayout.CENTER, 0, 0));
        btn.setBorder(new EmptyBorder(6, 0, 14, 0));
        btn.add(close);
        body.add(btn, BorderLayout.SOUTH);

        JDialog d = Dialogs.modal(owner, body);
        close.addActionListener(e -> d.dispose());
        d.getRootPane().setDefaultButton(close);
        Dialogs.show(d, owner);
    }

    private static void addRow(JPanel p, GridBagConstraints c, String k, String v, boolean strong) {
        c.gridx = 0; c.weightx = 0; c.anchor = GridBagConstraints.WEST; c.fill = GridBagConstraints.NONE;
        p.add(Ui.label(k, 13, Font.PLAIN, Theme.MUTED), c);
        c.gridx = 1; c.weightx = 1; c.anchor = GridBagConstraints.EAST; c.fill = GridBagConstraints.HORIZONTAL;
        javax.swing.JLabel val = Ui.label(v, strong ? 16 : 13, Font.BOLD, strong ? Theme.PRIMARY_DARK : Theme.TEXT);
        val.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        p.add(val, c);
        c.gridy++;
    }
}
