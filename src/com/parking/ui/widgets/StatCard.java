package com.parking.ui.widgets;

import com.parking.ui.Theme;
import com.parking.ui.Ui;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Path2D;
import java.util.List;
import javax.swing.Icon;
import javax.swing.JPanel;

/** KPI card: label + icon, big value, caption, and an optional sparkline or progress bar. */
public class StatCard extends JPanel {

    private final String title;
    private final Color accent;
    private final Icon icon;
    private String value = "-";
    private String sub = "";
    private List<Double> spark = List.of();
    private double progress = -1;

    public StatCard(String title, Color accent, Icon icon) {
        this.title = title;
        this.accent = accent;
        this.icon = icon;
        setOpaque(false);
        setPreferredSize(new Dimension(220, 118));
    }

    public void set(String value, String sub) {
        this.value = value;
        this.sub = sub;
        repaint();
    }

    public void setSpark(List<Double> data) { spark = data; progress = -1; repaint(); }

    public void setProgress(double p) { progress = p; spark = List.of(); repaint(); }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Ui.aa(g);
        int w = getWidth() - 1, h = getHeight() - 1;
        g2.setColor(Theme.SURFACE);
        g2.fillRoundRect(0, 0, w, h, 14, 14);
        g2.setColor(Theme.BORDER);
        g2.drawRoundRect(0, 0, w, h, 14, 14);
        // header
        g2.setFont(Theme.font(Font.PLAIN, 13));
        g2.setColor(Theme.MUTED);
        g2.drawString(title, 20, 30);
        icon.paintIcon(this, g2, w - 20 - icon.getIconWidth(), 16);
        // value
        g2.setFont(Theme.font(Font.BOLD, 30));
        g2.setColor(Theme.TEXT);
        g2.drawString(value, 20, 70);
        // caption pill
        g2.setFont(Theme.font(Font.BOLD, 11));
        int tw = g2.getFontMetrics().stringWidth(sub);
        if (!sub.isEmpty()) {
            g2.setColor(Ui.alpha(accent, 28));
            g2.fillRoundRect(20, 82, tw + 18, 22, 22, 22);
            g2.setColor(Theme.isDark() ? accent : accent.darker());
            g2.drawString(sub, 29, 97);
        }
        // sparkline / progress
        if (!spark.isEmpty()) {
            double max = spark.stream().mapToDouble(Double::doubleValue).max().orElse(1);
            double min = spark.stream().mapToDouble(Double::doubleValue).min().orElse(0);
            double range = Math.max(1e-9, max - min);
            int sx = w - 110, sw = 90, sy = 78, sh = 26;
            Path2D line = new Path2D.Double();
            Path2D area = new Path2D.Double();
            for (int i = 0; i < spark.size(); i++) {
                double x = sx + sw * i / (double) (spark.size() - 1);
                double y = sy + sh - sh * (spark.get(i) - min) / range;
                if (i == 0) { line.moveTo(x, y); area.moveTo(x, sy + sh); area.lineTo(x, y); }
                else { line.lineTo(x, y); area.lineTo(x, y); }
            }
            area.lineTo(sx + sw, sy + sh);
            area.closePath();
            g2.setPaint(new GradientPaint(0, sy, Ui.alpha(accent, 70), 0, sy + sh, Ui.alpha(accent, 0)));
            g2.fill(area);
            g2.setColor(accent);
            g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(line);
        } else if (progress >= 0) {
            int bx = w - 110, bw = 90, by = 92;
            g2.setColor(Theme.PRIMARY_SOFT);
            g2.fillRoundRect(bx, by, bw, 8, 8, 8);
            g2.setColor(accent);
            g2.fillRoundRect(bx, by, (int) (bw * Math.min(1, progress)), 8, 8, 8);
        }
        g2.dispose();
    }
}
