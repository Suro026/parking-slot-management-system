package com.parking.ui.widgets;

import com.parking.ui.Theme;
import com.parking.ui.Ui;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.util.ArrayList;
import java.util.List;
import java.util.function.DoubleFunction;
import javax.swing.JPanel;
import javax.swing.Timer;

/** Smooth gradient area chart with animated draw-in and a hover read-out. */
public class AreaChart extends JPanel {

    private List<String> labels = new ArrayList<>();
    private List<Double> values = new ArrayList<>();
    private Color color = Theme.ACCENT;
    private DoubleFunction<String> fmt = v -> String.format("%.0f", v);
    private double progress = 1;
    private int hover = -1;
    private Timer timer;

    public AreaChart() {
        setOpaque(false);
        setPreferredSize(new Dimension(400, 220));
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
            progress = Math.min(1, progress + 0.06);
            repaint();
            if (progress >= 1) ((Timer) e.getSource()).stop();
        });
        timer.start();
    }

    private void setHover(int i) { if (i != hover) { hover = i; repaint(); } }

    private static final int LEFT = 54, TOP = 14, RIGHT_PAD = 14, BOTTOM_PAD = 28;

    private double xAt(int i) {
        int n = values.size();
        return n <= 1 ? LEFT : LEFT + (getWidth() - LEFT - RIGHT_PAD) * i / (double) (n - 1);
    }

    private int indexAt(int mx) {
        int n = values.size();
        if (n == 0) return -1;
        int best = 0;
        for (int i = 1; i < n; i++) if (Math.abs(xAt(i) - mx) < Math.abs(xAt(best) - mx)) best = i;
        return best;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Ui.aa(g);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        int w = getWidth(), h = getHeight();
        int bottom = h - BOTTOM_PAD;
        int n = values.size();
        double max = values.stream().mapToDouble(Double::doubleValue).max().orElse(1);
        double niceMax = niceCeil(Math.max(1, max));
        g2.setFont(Theme.font(Font.PLAIN, 11));
        FontMetrics fm = g2.getFontMetrics();
        for (int i = 0; i <= 4; i++) {
            int y = bottom - (int) ((bottom - TOP) * i / 4.0);
            g2.setColor(Theme.BORDER);
            g2.setStroke(i == 0 ? new BasicStroke(1f)
                    : new BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10, new float[]{3, 4}, 0));
            g2.drawLine(LEFT, y, w - RIGHT_PAD, y);
            String t = fmt.apply(niceMax * i / 4.0);
            g2.setColor(Theme.MUTED);
            g2.drawString(t, LEFT - 10 - fm.stringWidth(t), y + 4);
        }
        if (n < 2) { g2.dispose(); return; }

        double[] xs = new double[n], ys = new double[n];
        for (int i = 0; i < n; i++) {
            xs[i] = xAt(i);
            ys[i] = bottom - (bottom - TOP) * (values.get(i) * progress) / niceMax;
        }
        Path2D line = smooth(xs, ys);
        Path2D area = new Path2D.Double(line);
        area.lineTo(xs[n - 1], bottom);
        area.lineTo(xs[0], bottom);
        area.closePath();
        g2.setPaint(new GradientPaint(0, TOP, Ui.alpha(color, 70), 0, bottom, Ui.alpha(color, 0)));
        g2.fill(area);
        g2.setColor(color);
        g2.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(line);

        // x labels
        g2.setFont(Theme.font(Font.PLAIN, 11));
        g2.setColor(Theme.MUTED);
        int step = Math.max(1, (int) Math.ceil(56.0 / ((w - LEFT - RIGHT_PAD) / (double) (n - 1))));
        for (int i = 0; i < n; i += step) {
            String s = labels.get(i);
            g2.drawString(s, (int) (xs[i] - g2.getFontMetrics().stringWidth(s) / 2.0), h - 8);
        }

        if (hover >= 0 && progress >= 1) {
            double hx = xs[hover], hy = ys[hover];
            g2.setColor(Ui.alpha(Theme.MUTED, 90));
            g2.setStroke(new BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10, new float[]{3, 3}, 0));
            g2.drawLine((int) hx, TOP, (int) hx, bottom);
            g2.setColor(Theme.SURFACE);
            g2.fill(new Ellipse2D.Double(hx - 6, hy - 6, 12, 12));
            g2.setColor(color);
            g2.setStroke(new BasicStroke(2.4f));
            g2.draw(new Ellipse2D.Double(hx - 5, hy - 5, 10, 10));
            String a = labels.get(hover), b = fmt.apply(values.get(hover));
            g2.setFont(Theme.font(Font.BOLD, 12));
            int tw = Math.max(g2.getFontMetrics().stringWidth(a), g2.getFontMetrics().stringWidth(b)) + 22;
            int tx = (int) Math.max(LEFT, Math.min(w - RIGHT_PAD - tw, hx - tw / 2.0));
            int ty = (int) Math.max(2, hy - 58);
            g2.setColor(Theme.PRIMARY);
            g2.fillRoundRect(tx, ty, tw, 44, 10, 10);
            g2.setColor(Theme.PRIMARY_FG);
            g2.setFont(Theme.font(Font.PLAIN, 11));
            g2.drawString(a, tx + 11, ty + 17);
            g2.setFont(Theme.font(Font.BOLD, 13));
            g2.drawString(b, tx + 11, ty + 35);
        }
        g2.dispose();
    }

    /** Catmull-Rom spline converted to cubic Beziers. */
    private static Path2D smooth(double[] x, double[] y) {
        Path2D p = new Path2D.Double();
        p.moveTo(x[0], y[0]);
        for (int i = 0; i < x.length - 1; i++) {
            double x0 = i > 0 ? x[i - 1] : x[i], y0 = i > 0 ? y[i - 1] : y[i];
            double x3 = i + 2 < x.length ? x[i + 2] : x[i + 1], y3 = i + 2 < x.length ? y[i + 2] : y[i + 1];
            double c1x = x[i] + (x[i + 1] - x0) / 6, c1y = y[i] + (y[i + 1] - y0) / 6;
            double c2x = x[i + 1] - (x3 - x[i]) / 6, c2y = y[i + 1] - (y3 - y[i]) / 6;
            p.curveTo(c1x, c1y, c2x, c2y, x[i + 1], y[i + 1]);
        }
        return p;
    }

    private static double niceCeil(double v) {
        double mag = Math.pow(10, Math.floor(Math.log10(v)));
        double f = v / mag;
        double nf = f <= 1 ? 1 : f <= 2 ? 2 : f <= 2.5 ? 2.5 : f <= 5 ? 5 : 10;
        return nf * mag;
    }
}
