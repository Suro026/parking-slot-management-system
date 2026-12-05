package com.parking.ui.widgets;

import com.parking.ui.Theme;
import com.parking.ui.Ui;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.DoubleFunction;
import javax.swing.JPanel;
import javax.swing.Timer;

/** Animated bar chart with hover read-out. */
public class BarChart extends JPanel {

    private List<String> labels = new ArrayList<>();
    private List<Double> values = new ArrayList<>();
    private Color color = Theme.ACCENT;
    private DoubleFunction<String> fmt = v -> String.format("%.0f", v);
    private double progress = 1;
    private int hover = -1;
    private Timer timer;

    public BarChart() {
        setOpaque(false);
        setPreferredSize(new Dimension(400, 200));
        MouseAdapter m = new MouseAdapter() {
            @Override public void mouseMoved(MouseEvent e) { setHover(indexAt(e.getX())); }
            @Override public void mouseExited(MouseEvent e) { setHover(-1); }
        };
        addMouseMotionListener(m);
        addMouseListener(m);
    }

    public void setColor(Color c) { color = c; }

    public void setFormatter(DoubleFunction<String> f) { fmt = f; }

    public void setData(List<String> labels, List<Double> values) {
        this.labels = labels;
        this.values = values;
        progress = 0;
        if (timer != null) timer.stop();
        timer = new Timer(14, e -> {
            progress = Math.min(1, progress + 0.07);
            repaint();
            if (progress >= 1) ((Timer) e.getSource()).stop();
        });
        timer.start();
    }

    private void setHover(int i) {
        if (i != hover) { hover = i; repaint(); }
    }

    private int indexAt(int x) {
        if (values.isEmpty()) return -1;
        int left = 46, right = getWidth() - 8;
        double slot = (right - left) / (double) values.size();
        int i = (int) ((x - left) / slot);
        return i >= 0 && i < values.size() ? i : -1;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Ui.aa(g);
        int w = getWidth(), h = getHeight();
        int left = 46, right = w - 8, top = 24, bottom = h - 28;
        double max = values.stream().mapToDouble(Double::doubleValue).max().orElse(1);
        if (max <= 0) max = 1;
        double niceMax = niceCeil(max);
        g2.setFont(Theme.font(Font.PLAIN, 11));
        FontMetrics fm = g2.getFontMetrics();
        for (int i = 0; i <= 4; i++) {
            int y = bottom - (int) ((bottom - top) * i / 4.0);
            g2.setColor(i == 0 ? Theme.BORDER : new Color(0xEEF2F7));
            g2.drawLine(left, y, right, y);
            String t = fmt.apply(niceMax * i / 4.0);
            g2.setColor(Theme.MUTED);
            g2.drawString(t, left - 8 - fm.stringWidth(t), y + 4);
        }
        int n = values.size();
        if (n == 0) { g2.dispose(); return; }
        double slot = (right - left) / (double) n;
        int bw = (int) Math.min(46, slot * 0.58);
        for (int i = 0; i < n; i++) {
            double v = values.get(i) * progress;
            int bh = (int) ((bottom - top) * v / niceMax);
            int x = (int) (left + slot * i + (slot - bw) / 2);
            int y = bottom - bh;
            boolean hv = i == hover;
            Color c = hv ? color.darker() : color;
            g2.setPaint(new GradientPaint(0, y, hv ? color : c.brighter(), 0, bottom, c));
            if (bh > 0) {
                g2.fillRoundRect(x, y, bw, bh + 8, 10, 10);
                g2.setColor(Theme.SURFACE);
                g2.fillRect(x - 1, bottom + 1, bw + 2, 10);
            }
            g2.setColor(hv ? Theme.TEXT : Theme.MUTED);
            g2.setFont(Theme.font(hv ? Font.BOLD : Font.PLAIN, 11));
            String lab = labels.get(i);
            if (n <= 16 || i % 2 == 0) {
                g2.drawString(lab, (int) (x + bw / 2.0 - g2.getFontMetrics().stringWidth(lab) / 2.0), bottom + 18);
            }
            if (hv && progress >= 1) {
                String tip = fmt.apply(values.get(i));
                g2.setFont(Theme.font(Font.BOLD, 12));
                int tw = g2.getFontMetrics().stringWidth(tip) + 18;
                int tx = Math.max(left, Math.min(right - tw, x + bw / 2 - tw / 2));
                int ty = Math.max(2, y - 34);
                g2.setColor(Theme.PRIMARY);
                g2.fillRoundRect(tx, ty, tw, 26, 10, 10);
                g2.setColor(Theme.PRIMARY_FG);
                g2.drawString(tip, tx + 9, ty + 17);
            }
        }
        g2.dispose();
    }

    private static double niceCeil(double v) {
        double mag = Math.pow(10, Math.floor(Math.log10(v)));
        double f = v / mag;
        double nf = f <= 1 ? 1 : f <= 2 ? 2 : f <= 2.5 ? 2.5 : f <= 5 ? 5 : 10;
        return nf * mag;
    }
}
