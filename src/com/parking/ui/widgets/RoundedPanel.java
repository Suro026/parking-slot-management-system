package com.parking.ui.widgets;

import com.parking.ui.Theme;
import com.parking.ui.Ui;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

/** Card: thin border, rounded corners, optional soft shadow (used for pop-ups). */
public class RoundedPanel extends JPanel {

    private final int arc;
    private final int padding;
    private int shadow;

    public RoundedPanel(LayoutManager lm, int padding) { this(lm, padding, 14); }

    public RoundedPanel(LayoutManager lm, int padding, int arc) {
        super(lm);
        this.arc = arc;
        this.padding = padding;
        setOpaque(false);
        applyBorder();
    }

    /** Adds a drop shadow around the card (for floating dialogs). */
    public RoundedPanel withShadow() {
        shadow = 8;
        applyBorder();
        return this;
    }

    private void applyBorder() {
        int p = shadow + 1 + padding;
        setBorder(new EmptyBorder(p, p, p + (shadow > 0 ? 2 : 0), p));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Ui.aa(g);
        int w = getWidth(), h = getHeight();
        for (int i = 0; i < shadow; i++) {
            g2.setColor(new Color(0, 0, 0, 3 + i * 2));
            g2.fillRoundRect(i, i + 2, w - 2 * i, h - 2 * i - 2, arc + 8, arc + 8);
        }
        g2.setColor(Theme.SURFACE);
        g2.fillRoundRect(shadow, shadow, w - 2 * shadow - 1, h - 2 * shadow - 1, arc, arc);
        g2.setColor(Theme.BORDER);
        g2.drawRoundRect(shadow, shadow, w - 2 * shadow - 1, h - 2 * shadow - 1, arc, arc);
        g2.dispose();
        super.paintComponent(g);
    }
}
