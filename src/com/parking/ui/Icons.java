package com.parking.ui;

import com.parking.model.VehicleType;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.Icon;

/** Vector icons drawn with Java2D so no image files are needed. */
public final class Icons {

    private Icons() { }

    /** Draws a vehicle silhouette inside the box (x,y,w,h). */
    public static void paintVehicle(Graphics2D g, VehicleType type, double x, double y, double w, double h,
                                    Color color, Color knock) {
        g.setColor(color);
        switch (type) {
            case CAR, EV -> {
                g.fill(new RoundRectangle2D.Double(x, y + h * 0.42, w, h * 0.34, h * 0.2, h * 0.2));
                Path2D cab = new Path2D.Double();
                cab.moveTo(x + w * 0.16, y + h * 0.46);
                cab.lineTo(x + w * 0.30, y + h * 0.14);
                cab.lineTo(x + w * 0.70, y + h * 0.14);
                cab.lineTo(x + w * 0.88, y + h * 0.46);
                cab.closePath();
                g.fill(cab);
                g.setColor(knock);
                Path2D win = new Path2D.Double();
                win.moveTo(x + w * 0.27, y + h * 0.42);
                win.lineTo(x + w * 0.36, y + h * 0.22);
                win.lineTo(x + w * 0.64, y + h * 0.22);
                win.lineTo(x + w * 0.76, y + h * 0.42);
                win.closePath();
                g.fill(win);
                if (type == VehicleType.EV) {
                    g.setColor(color);
                    Path2D bolt = new Path2D.Double();
                    bolt.moveTo(x + w * 0.54, y + h * 0.24);
                    bolt.lineTo(x + w * 0.42, y + h * 0.36);
                    bolt.lineTo(x + w * 0.51, y + h * 0.36);
                    bolt.lineTo(x + w * 0.46, y + h * 0.48);
                    bolt.lineTo(x + w * 0.60, y + h * 0.33);
                    bolt.lineTo(x + w * 0.51, y + h * 0.33);
                    bolt.closePath();
                    g.fill(bolt);
                }
                wheel(g, x + w * 0.27, y + h * 0.76, h * 0.2, color, knock);
                wheel(g, x + w * 0.74, y + h * 0.76, h * 0.2, color, knock);
            }
            case BIKE -> {
                g.setStroke(new BasicStroke((float) (h * 0.07), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                double r = h * 0.2;
                g.draw(new Ellipse2D.Double(x + w * 0.08, y + h * 0.58 - r + h * 0.1, r * 2, r * 2));
                g.draw(new Ellipse2D.Double(x + w * 0.92 - r * 2, y + h * 0.58 - r + h * 0.1, r * 2, r * 2));
                Path2D frame = new Path2D.Double();
                frame.moveTo(x + w * 0.08 + r, y + h * 0.68);
                frame.lineTo(x + w * 0.42, y + h * 0.36);
                frame.lineTo(x + w * 0.72, y + h * 0.36);
                frame.lineTo(x + w * 0.92 - r, y + h * 0.68);
                frame.moveTo(x + w * 0.42, y + h * 0.36);
                frame.lineTo(x + w * 0.50, y + h * 0.68);
                frame.lineTo(x + w * 0.92 - r, y + h * 0.68);
                frame.moveTo(x + w * 0.72, y + h * 0.36);
                frame.lineTo(x + w * 0.66, y + h * 0.16);
                frame.lineTo(x + w * 0.80, y + h * 0.16);
                g.draw(frame);
                g.fill(new RoundRectangle2D.Double(x + w * 0.30, y + h * 0.28, w * 0.2, h * 0.07, 4, 4));
            }
            case TRUCK -> {
                g.fill(new RoundRectangle2D.Double(x, y + h * 0.16, w * 0.62, h * 0.56, h * 0.1, h * 0.1));
                Path2D cab = new Path2D.Double();
                cab.moveTo(x + w * 0.66, y + h * 0.32);
                cab.lineTo(x + w * 0.84, y + h * 0.32);
                cab.lineTo(x + w, y + h * 0.5);
                cab.lineTo(x + w, y + h * 0.72);
                cab.lineTo(x + w * 0.66, y + h * 0.72);
                cab.closePath();
                g.fill(cab);
                g.setColor(knock);
                g.fill(new RoundRectangle2D.Double(x + w * 0.72, y + h * 0.4, w * 0.13, h * 0.13, 3, 3));
                wheel(g, x + w * 0.2, y + h * 0.76, h * 0.19, color, knock);
                wheel(g, x + w * 0.46, y + h * 0.76, h * 0.19, color, knock);
                wheel(g, x + w * 0.82, y + h * 0.76, h * 0.19, color, knock);
            }
        }
    }

    private static void wheel(Graphics2D g, double cx, double cy, double r, Color c, Color knock) {
        g.setColor(knock);
        g.fill(new Ellipse2D.Double(cx - r - 1.5, cy - r - 1.5, 2 * r + 3, 2 * r + 3));
        g.setColor(c);
        g.fill(new Ellipse2D.Double(cx - r, cy - r, 2 * r, 2 * r));
        g.setColor(knock);
        g.fill(new Ellipse2D.Double(cx - r * 0.4, cy - r * 0.4, r * 0.8, r * 0.8));
    }

    public static Icon vehicle(VehicleType t, int w, int h, Color c, Color knock) {
        return new Icon() {
            @Override public void paintIcon(Component comp, Graphics g, int x, int y) {
                Graphics2D g2 = Ui.aa(g);
                paintVehicle(g2, t, x, y, w, h, c, knock);
                g2.dispose();
            }
            @Override public int getIconWidth() { return w; }
            @Override public int getIconHeight() { return h; }
        };
    }

    /** Navigation / toolbar icons by key. */
    public static Icon nav(String key, int size, Color color) {
        return new Icon() {
            @Override public void paintIcon(Component comp, Graphics g, int x, int y) {
                Graphics2D g2 = Ui.aa(g);
                g2.translate(x, y);
                g2.setColor(color);
                float sw = Math.max(1.6f, size / 11f);
                g2.setStroke(new BasicStroke(sw, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                double s = size;
                switch (key) {
                    case "dashboard" -> {
                        double a = s * 0.40, gap = s * 0.12, o = s * 0.04;
                        g2.fill(new RoundRectangle2D.Double(o, o, a, a, 5, 5));
                        g2.fill(new RoundRectangle2D.Double(o + a + gap, o, a, a * 0.62, 5, 5));
                        g2.fill(new RoundRectangle2D.Double(o, o + a + gap, a, a * 0.62, 5, 5));
                        g2.fill(new RoundRectangle2D.Double(o + a + gap, o + a * 0.62 + gap, a, a * 1.38 - gap + 0.0, 5, 5));
                    }
                    case "slots" -> {
                        g2.draw(new RoundRectangle2D.Double(s * 0.1, s * 0.1, s * 0.8, s * 0.8, 7, 7));
                        g2.setFont(Theme.font(java.awt.Font.BOLD, size * 0.62f));
                        var fm = g2.getFontMetrics();
                        g2.drawString("P", (float) (s / 2 - fm.stringWidth("P") / 2.0), (float) (s / 2 + fm.getAscent() * 0.36));
                    }
                    case "entry" -> {
                        Path2D p = new Path2D.Double();
                        p.moveTo(s * 0.55, s * 0.12); p.lineTo(s * 0.85, s * 0.12); p.lineTo(s * 0.85, s * 0.88); p.lineTo(s * 0.55, s * 0.88);
                        g2.draw(p);
                        g2.drawLine((int) (s * 0.1), (int) (s * 0.5), (int) (s * 0.62), (int) (s * 0.5));
                        g2.drawLine((int) (s * 0.62), (int) (s * 0.5), (int) (s * 0.42), (int) (s * 0.3));
                        g2.drawLine((int) (s * 0.62), (int) (s * 0.5), (int) (s * 0.42), (int) (s * 0.7));
                    }
                    case "exit" -> {
                        Path2D p = new Path2D.Double();
                        p.moveTo(s * 0.45, s * 0.12); p.lineTo(s * 0.15, s * 0.12); p.lineTo(s * 0.15, s * 0.88); p.lineTo(s * 0.45, s * 0.88);
                        g2.draw(p);
                        g2.drawLine((int) (s * 0.38), (int) (s * 0.5), (int) (s * 0.9), (int) (s * 0.5));
                        g2.drawLine((int) (s * 0.9), (int) (s * 0.5), (int) (s * 0.7), (int) (s * 0.3));
                        g2.drawLine((int) (s * 0.9), (int) (s * 0.5), (int) (s * 0.7), (int) (s * 0.7));
                    }
                    case "history" -> {
                        g2.draw(new Ellipse2D.Double(s * 0.1, s * 0.1, s * 0.8, s * 0.8));
                        g2.drawLine((int) (s * 0.5), (int) (s * 0.3), (int) (s * 0.5), (int) (s * 0.52));
                        g2.drawLine((int) (s * 0.5), (int) (s * 0.52), (int) (s * 0.66), (int) (s * 0.62));
                    }
                    case "reports" -> {
                        double bw = s * 0.2;
                        g2.fill(new RoundRectangle2D.Double(s * 0.1, s * 0.55, bw, s * 0.35, 4, 4));
                        g2.fill(new RoundRectangle2D.Double(s * 0.4, s * 0.3, bw, s * 0.6, 4, 4));
                        g2.fill(new RoundRectangle2D.Double(s * 0.7, s * 0.12, bw, s * 0.78, 4, 4));
                    }
                    case "admin" -> {
                        for (int i = 0; i < 3; i++) {
                            double yy = s * (0.2 + 0.3 * i);
                            g2.draw(new java.awt.geom.Line2D.Double(s * 0.1, yy, s * 0.9, yy));
                            double kx = s * (i == 0 ? 0.65 : i == 1 ? 0.3 : 0.55);
                            g2.setColor(Theme.SIDEBAR);
                            g2.fill(new Ellipse2D.Double(kx - s * 0.1, yy - s * 0.1, s * 0.2, s * 0.2));
                            g2.setColor(color);
                            g2.draw(new Ellipse2D.Double(kx - s * 0.1, yy - s * 0.1, s * 0.2, s * 0.2));
                        }
                    }
                    case "logout" -> {
                        Path2D p = new Path2D.Double();
                        p.moveTo(s * 0.45, s * 0.12); p.lineTo(s * 0.15, s * 0.12); p.lineTo(s * 0.15, s * 0.88); p.lineTo(s * 0.45, s * 0.88);
                        g2.draw(p);
                        g2.drawLine((int) (s * 0.38), (int) (s * 0.5), (int) (s * 0.88), (int) (s * 0.5));
                        g2.drawLine((int) (s * 0.88), (int) (s * 0.5), (int) (s * 0.7), (int) (s * 0.32));
                        g2.drawLine((int) (s * 0.88), (int) (s * 0.5), (int) (s * 0.7), (int) (s * 0.68));
                    }
                    case "sun" -> {
                        g2.draw(new Ellipse2D.Double(s * 0.3, s * 0.3, s * 0.4, s * 0.4));
                        for (int i = 0; i < 8; i++) {
                            double a = Math.PI / 4 * i;
                            g2.draw(new java.awt.geom.Line2D.Double(s / 2 + Math.cos(a) * s * 0.34, s / 2 + Math.sin(a) * s * 0.34,
                                    s / 2 + Math.cos(a) * s * 0.46, s / 2 + Math.sin(a) * s * 0.46));
                        }
                    }
                    case "moon" -> {
                        java.awt.geom.Area moon = new java.awt.geom.Area(new Ellipse2D.Double(s * 0.14, s * 0.14, s * 0.72, s * 0.72));
                        moon.subtract(new java.awt.geom.Area(new Ellipse2D.Double(s * 0.36, s * 0.04, s * 0.7, s * 0.7)));
                        g2.fill(moon);
                    }
                    case "plus" -> {
                        g2.drawLine((int) (s * 0.5), (int) (s * 0.15), (int) (s * 0.5), (int) (s * 0.85));
                        g2.drawLine((int) (s * 0.15), (int) (s * 0.5), (int) (s * 0.85), (int) (s * 0.5));
                    }
                    case "search" -> {
                        g2.draw(new Ellipse2D.Double(s * 0.12, s * 0.12, s * 0.52, s * 0.52));
                        g2.drawLine((int) (s * 0.58), (int) (s * 0.58), (int) (s * 0.88), (int) (s * 0.88));
                    }
                    case "download" -> {
                        g2.drawLine((int) (s * 0.5), (int) (s * 0.12), (int) (s * 0.5), (int) (s * 0.65));
                        g2.drawLine((int) (s * 0.5), (int) (s * 0.65), (int) (s * 0.3), (int) (s * 0.45));
                        g2.drawLine((int) (s * 0.5), (int) (s * 0.65), (int) (s * 0.7), (int) (s * 0.45));
                        g2.drawLine((int) (s * 0.15), (int) (s * 0.88), (int) (s * 0.85), (int) (s * 0.88));
                    }
                    case "check" -> {
                        g2.drawLine((int) (s * 0.15), (int) (s * 0.52), (int) (s * 0.4), (int) (s * 0.76));
                        g2.drawLine((int) (s * 0.4), (int) (s * 0.76), (int) (s * 0.86), (int) (s * 0.24));
                    }
                    case "wallet" -> {
                        g2.draw(new RoundRectangle2D.Double(s * 0.08, s * 0.22, s * 0.84, s * 0.6, 8, 8));
                        g2.fill(new Ellipse2D.Double(s * 0.64, s * 0.44, s * 0.14, s * 0.14));
                    }
                    case "grid" -> {
                        double a = s * 0.3;
                        for (int i = 0; i < 2; i++) for (int j = 0; j < 2; j++)
                            g2.draw(new RoundRectangle2D.Double(s * 0.12 + j * (a + s * 0.16), s * 0.12 + i * (a + s * 0.16), a, a, 4, 4));
                    }
                    default -> g2.draw(new Ellipse2D.Double(s * 0.2, s * 0.2, s * 0.6, s * 0.6));
                }
                g2.dispose();
            }
            @Override public int getIconWidth() { return size; }
            @Override public int getIconHeight() { return size; }
        };
    }
}
