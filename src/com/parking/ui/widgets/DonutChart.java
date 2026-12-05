package com.parking.ui.widgets;

import com.parking.ui.Theme;
import com.parking.ui.Ui;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Arc2D;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JPanel;
import javax.swing.Timer;

/** Animated donut with centre text. */
public class DonutChart extends JPanel {

    private final List<Double> values = new ArrayList<>();
    private final List<Color> colors = new ArrayList<>();
    private String big = "", small = "";
    private double progress = 1;
    private Timer timer;

    public DonutChart() {
        setOpaque(false);
        setPreferredSize(new Dimension(150, 150));
    }

    public void setData(List<Double> v, List<Color> c, String big, String small) {
        values.clear(); values.addAll(v);
        colors.clear(); colors.addAll(c);
        this.big = big;
        this.small = small;
        progress = 0;
        if (timer != null) timer.stop();
        timer = new Timer(14, e -> {
            progress = Math.min(1, progress + 0.05);
            repaint();
            if (progress >= 1) ((Timer) e.getSource()).stop();
        });
        timer.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Ui.aa(g);
        int size = Math.min(getWidth(), getHeight()) - 16;
        int x = (getWidth() - size) / 2, y = (getHeight() - size) / 2;
        float stroke = size * 0.15f;
        double total = values.stream().mapToDouble(Double::doubleValue).sum();
        g2.setStroke(new BasicStroke(stroke, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND));
        g2.setColor(new Color(0xEEF2F7));
        g2.drawOval((int) (x + stroke / 2), (int) (y + stroke / 2), (int) (size - stroke), (int) (size - stroke));
        if (total > 0) {
            double start = 90;
            for (int i = 0; i < values.size(); i++) {
                double sweep = -360.0 * values.get(i) / total * progress;
                g2.setColor(colors.get(i));
                g2.draw(new Arc2D.Double(x + stroke / 2, y + stroke / 2, size - stroke, size - stroke, start, sweep, Arc2D.OPEN));
                start += sweep;
            }
        }
        g2.setColor(Theme.TEXT);
        g2.setFont(Theme.font(Font.BOLD, size * 0.2f));
        int bw = g2.getFontMetrics().stringWidth(big);
        g2.drawString(big, getWidth() / 2 - bw / 2, getHeight() / 2 + 4);
        g2.setColor(Theme.MUTED);
        g2.setFont(Theme.font(Font.PLAIN, 12));
        int sw = g2.getFontMetrics().stringWidth(small);
        g2.drawString(small, getWidth() / 2 - sw / 2, getHeight() / 2 + 24);
        g2.dispose();
    }
}
