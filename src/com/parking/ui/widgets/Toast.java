package com.parking.ui.widgets;

import com.parking.ui.Theme;
import com.parking.ui.Ui;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Window;
import javax.swing.JPanel;
import javax.swing.JWindow;
import javax.swing.Timer;

/** Small slide-in notification shown in the corner of a window. */
public final class Toast {

    public enum Kind { SUCCESS, ERROR, INFO }

    private Toast() { }

    public static void show(Window owner, String message, Kind kind) {
        if (owner == null) return;
        Color accent = switch (kind) {
            case SUCCESS -> Theme.SUCCESS;
            case ERROR -> Theme.DANGER;
            case INFO -> Theme.PRIMARY;
        };
        JWindow win = new JWindow(owner);
        win.setBackground(new Color(0, 0, 0, 0));
        JPanel p = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = Ui.aa(g);
                g2.setColor(new Color(15, 23, 42, 40));
                g2.fillRoundRect(2, 4, getWidth() - 4, getHeight() - 4, 18, 18);
                g2.setColor(new Color(0x111827));
                g2.fillRoundRect(0, 0, getWidth() - 4, getHeight() - 6, 16, 16);
                g2.setColor(accent);
                g2.fillRoundRect(12, 12, 5, getHeight() - 30, 5, 5);
                g2.setColor(Color.WHITE);
                g2.setFont(Theme.font(Font.PLAIN, 13));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(message, 30, (getHeight() - 6 + fm.getAscent() - fm.getDescent()) / 2);
                g2.dispose();
            }
        };
        p.setOpaque(false);
        FontMetrics fm = p.getFontMetrics(Theme.font(Font.PLAIN, 13));
        int w = Math.min(520, fm.stringWidth(message) + 66);
        p.setPreferredSize(new Dimension(w, 58));
        win.setContentPane(p);
        win.pack();
        int x = owner.getX() + owner.getWidth() - win.getWidth() - 28;
        int y = owner.getY() + owner.getHeight() - win.getHeight() - 36;
        win.setLocation(x, y + 20);
        win.setOpacity(0f);
        win.setVisible(true);
        int[] tick = {0};
        Timer t = new Timer(16, null);
        t.addActionListener(e -> {
            tick[0]++;
            if (tick[0] <= 12) {
                win.setOpacity(Math.min(1f, tick[0] / 12f));
                win.setLocation(x, y + 20 - (int) (20 * tick[0] / 12.0));
            } else if (tick[0] > 12 + 170) {
                float o = 1f - (tick[0] - 182) / 14f;
                if (o <= 0) { t.stop(); win.dispose(); } else win.setOpacity(o);
            }
        });
        t.start();
    }
}
