package com.parking.ui.widgets;

import com.parking.ui.Theme;
import com.parking.ui.Ui;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.Icon;
import javax.swing.JButton;

/** Flat button with hover / press feedback. ACCENT keeps the indigo gradient used on the login screen. */
public class FancyButton extends JButton {

    public enum Kind { PRIMARY, SUCCESS, DANGER, GHOST, SOFT, ACCENT }

    private final Kind kind;
    private boolean hover, press;

    public FancyButton(String text, Kind kind) {
        super(text);
        this.kind = kind;
        setFont(Theme.font(Font.BOLD, 13));
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setIconTextGap(8);
        setMargin(new java.awt.Insets(0, 0, 0, 0));
        setForeground(switch (kind) {
            case PRIMARY -> Theme.PRIMARY_FG;
            case GHOST, SOFT -> Theme.TEXT;
            default -> Color.WHITE;
        });
        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
            @Override public void mouseExited(MouseEvent e) { hover = false; press = false; repaint(); }
            @Override public void mousePressed(MouseEvent e) { press = true; repaint(); }
            @Override public void mouseReleased(MouseEvent e) { press = false; repaint(); }
        });
    }

    public FancyButton(String text, Icon icon, Kind kind) {
        this(text, kind);
        setIcon(icon);
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        return new Dimension(d.width + 30, Math.max(40, d.height + 12));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Ui.aa(g);
        int w = getWidth(), h = getHeight();
        boolean on = isEnabled();
        Color base = switch (kind) {
            case PRIMARY -> Theme.PRIMARY;
            case SUCCESS -> Theme.SUCCESS.darker();
            case DANGER -> Theme.DANGER;
            case SOFT -> Theme.PRIMARY_SOFT;
            case GHOST -> Theme.SURFACE;
            case ACCENT -> new Color(0x6366F1);
        };
        if (!on) {
            g2.setColor(Theme.PRIMARY_SOFT);
            g2.fillRoundRect(0, 0, w, h, 10, 10);
            setForeground(Theme.MUTED);
        } else if (kind == Kind.ACCENT) {
            g2.setPaint(new GradientPaint(0, 0, hover ? base.brighter() : base, 0, h, hover ? new Color(0x4F46E5) : new Color(0x5457E6)));
            g2.fillRoundRect(0, 0, w, h - 2, 14, 14);
        } else {
            Color fill = base;
            if (hover) fill = switch (kind) {
                case PRIMARY -> Theme.PRIMARY_DARK;
                case SOFT -> Theme.BORDER;
                case GHOST -> Theme.PRIMARY_SOFT;
                default -> base.darker();
            };
            if (press) fill = fill.darker();
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, w, h, 10, 10);
            if (kind == Kind.GHOST) {
                g2.setColor(Theme.BORDER);
                g2.drawRoundRect(0, 0, w - 1, h - 1, 10, 10);
            }
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
