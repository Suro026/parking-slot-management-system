package com.parking.ui.panels;

import com.parking.model.ParkingSlot;
import com.parking.model.SlotStatus;
import com.parking.model.Ticket;
import com.parking.model.VehicleType;
import com.parking.service.ParkingService;
import com.parking.ui.AppContext;
import com.parking.ui.BasePanel;
import com.parking.ui.Icons;
import com.parking.ui.Theme;
import com.parking.ui.Ui;
import com.parking.ui.widgets.AreaChart;
import com.parking.ui.widgets.DonutChart;
import com.parking.ui.widgets.RoundedPanel;
import com.parking.ui.widgets.StatCard;
import com.parking.util.Format;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

/** Overview page: KPIs, live map, occupancy donut, revenue and recent activity. */
public class DashboardPanel extends BasePanel {

    private final StatCard total = new StatCard("Total slots", Theme.ACCENT, Icons.nav("slots", 20, Theme.MUTED));
    private final StatCard free = new StatCard("Available now", Theme.SUCCESS, Icons.nav("check", 20, Theme.MUTED));
    private final StatCard busy = new StatCard("Occupied", Theme.DANGER, Icons.nav("entry", 20, Theme.MUTED));
    private final StatCard money = new StatCard("Today's revenue", Theme.WARN, Icons.nav("wallet", 20, Theme.MUTED));
    private final MiniMap map = new MiniMap();
    private final DonutChart donut = new DonutChart();
    private final JPanel legend = Ui.clear(new GridLayout(0, 1, 0, 8));
    private final AreaChart revenue = new AreaChart();
    private final JPanel activity = Ui.clear(new GridLayout(0, 1, 0, 4));

    public DashboardPanel(AppContext ctx) {
        super(ctx);
        JPanel page = Ui.clear(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH;

        JPanel stats = Ui.clear(new GridLayout(1, 4, 16, 0));
        stats.add(total); stats.add(free); stats.add(busy); stats.add(money);
        c.gridx = 0; c.gridy = 0; c.gridwidth = 2; c.weightx = 1; c.insets = new Insets(0, 0, 16, 0);
        page.add(stats, c);

        revenue.setColor(Theme.ACCENT);
        revenue.setFormatter(v -> Format.money(v));
        c.gridwidth = 1; c.gridy = 1; c.weightx = 0.62; c.weighty = 0.5; c.insets = new Insets(0, 0, 16, 16);
        page.add(card("Revenue", "Collected fees over the last 7 days", revenue), c);
        JPanel donutBody = Ui.clear(new BorderLayout(0, 8));
        donutBody.add(donut, BorderLayout.CENTER);
        donutBody.add(legend, BorderLayout.SOUTH);
        c.gridx = 1; c.weightx = 0.38; c.insets = new Insets(0, 0, 16, 0);
        page.add(card("Occupancy", "Bays in use by vehicle category", donutBody), c);

        c.gridx = 0; c.gridy = 2; c.weightx = 0.62; c.weighty = 0.5; c.insets = new Insets(0, 0, 0, 16);
        page.add(card("Live parking map", "Every bay, colour-coded. Click to open the full slot map.", map), c);
        c.gridx = 1; c.weightx = 0.38; c.insets = new Insets(0, 0, 0, 0);
        page.add(card("Recent activity", "Latest entries and exits", activity), c);

        add(Ui.scroll(page), BorderLayout.CENTER);
        map.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { ctx.goTo("slots"); }
        });
    }

    @Override
    public void refresh() {
        ParkingService ps = ctx.parking();
        Map<SlotStatus, Long> by = ps.countByStatus();
        long all = ps.getSlots().size();
        long occ = by.get(SlotStatus.OCCUPIED);
        total.set(String.valueOf(all), ps.getFloors().size() + " floors");
        free.set(String.valueOf(by.get(SlotStatus.AVAILABLE)), by.get(SlotStatus.RESERVED) + " reserved");
        busy.set(String.valueOf(occ), all == 0 ? "" : Math.round(100.0 * occ / all) + "% full");
        double today = ctx.reports().revenueOn(LocalDate.now());
        money.set(Format.money(today), ps.getCompletedTickets().stream()
                .filter(t -> t.getExitTime().toLocalDate().equals(LocalDate.now())).count() + " exits today");
        map.repaint();

        // donut by type
        List<Double> vals = new ArrayList<>();
        List<Color> cols = new ArrayList<>();
        legend.removeAll();
        for (VehicleType t : VehicleType.values()) {
            long used = ps.getSlots().stream().filter(s -> s.getType() == t && s.getStatus() == SlotStatus.OCCUPIED).count();
            long cap = ps.getSlots().stream().filter(s -> s.getType() == t).count();
            vals.add((double) used);
            cols.add(Theme.typeColor(t));
            legend.add(legendRow(t.getLabel(), used + " / " + cap, Theme.typeColor(t)));
        }
        donut.setData(vals, cols, all == 0 ? "0%" : Math.round(100.0 * occ / all) + "%", "occupied");

        Map<LocalDate, Double> rev = ctx.reports().revenueByDay(7);
        List<String> labels = new ArrayList<>();
        List<Double> values = new ArrayList<>();
        rev.forEach((d, v) -> { labels.add(d.format(Format.DAY)); values.add(v); });
        revenue.setData(labels, values);

        free.setProgress(all == 0 ? 0 : by.get(SlotStatus.AVAILABLE) / (double) all);
        busy.setProgress(all == 0 ? 0 : occ / (double) all);
        money.setSpark(new ArrayList<>(rev.values()));
        rebuildActivity();
        revalidate();
        repaint();
    }

    private JPanel legendRow(String name, String val, Color c) {
        JPanel r = Ui.clear(new BorderLayout(8, 0));
        JComponent dot = new JComponent() {
            { setPreferredSize(new Dimension(12, 12)); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = Ui.aa(g);
                g2.setColor(c);
                g2.fillRoundRect(0, 1, 10, 10, 4, 4);
                g2.dispose();
            }
        };
        r.add(dot, BorderLayout.WEST);
        r.add(Ui.label(name, 13, Font.PLAIN, Theme.TEXT), BorderLayout.CENTER);
        JLabel v = Ui.label(val, 13, Font.BOLD, Theme.TEXT);
        v.setBorder(new EmptyBorder(0, 0, 0, 10));
        r.add(v, BorderLayout.EAST);
        return r;
    }

    private record Event(LocalDateTime when, Ticket ticket, boolean exit) { }

    private void rebuildActivity() {
        activity.removeAll();
        List<Event> events = new ArrayList<>();
        for (Ticket t : ctx.parking().getAllTickets()) {
            events.add(new Event(t.getEntryTime(), t, false));
            if (!t.isActive()) events.add(new Event(t.getExitTime(), t, true));
        }
        events.sort(Comparator.comparing(Event::when).reversed());
        events.stream().limit(6).forEach(e -> activity.add(activityRow(e)));
    }

    private JPanel activityRow(Event e) {
        JPanel r = Ui.clear(new BorderLayout(12, 0));
        r.setBorder(new EmptyBorder(4, 0, 4, 0));
        Color c = e.exit() ? Theme.SUCCESS : Theme.ACCENT;
        JComponent badge = new JComponent() {
            { setPreferredSize(new Dimension(38, 38)); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = Ui.aa(g);
                g2.setColor(Ui.alpha(c, 30));
                g2.fillRoundRect(0, 0, 38, 38, 14, 14);
                Icons.nav(e.exit() ? "exit" : "entry", 18, c).paintIcon(this, g2, 10, 10);
                g2.dispose();
            }
        };
        JPanel text = Ui.clear(new GridLayout(2, 1));
        text.add(Ui.label(e.ticket().getPlate(), 14, Font.BOLD, Theme.TEXT));
        text.add(Ui.label((e.exit() ? "Left " : "Entered ") + e.ticket().getSlotId() + "  •  " + e.when().format(Format.TIME),
                12, Font.PLAIN, Theme.MUTED));
        r.add(badge, BorderLayout.WEST);
        r.add(text, BorderLayout.CENTER);
        r.add(Ui.label(e.exit() ? Format.money(e.ticket().getFee()) : e.ticket().getType().getLabel(), 13, Font.BOLD,
                e.exit() ? new Color(0x047857) : Theme.MUTED), BorderLayout.EAST);
        return r;
    }

    /** Top-down parking lot: asphalt, painted bays, a driving lane, and little cars in occupied bays. */
    private final class MiniMap extends JComponent {
        private static final int BAY_W = 40, BAY_H = 44, LANE = 22, LABEL_W = 96;
        private final Color[] carColors = {
            new Color(0x2563EB), new Color(0xDC2626), new Color(0xE5E7EB), new Color(0x1F2937),
            new Color(0x0EA5E9), new Color(0xF59E0B), new Color(0x7C3AED), new Color(0x10B981)};

        MiniMap() {
            setPreferredSize(new Dimension(520, 400));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Ui.aa(g);
            ParkingService ps = ctx.parking();
            Color asphalt = new Color(0x3A404B);
            Color paint = new Color(0xF3F4F6);
            int y = 4;
            for (int floor : ps.getFloors()) {
                List<ParkingSlot> list = ps.getSlots().stream().filter(s -> s.getFloor() == floor).toList();
                int top = (list.size() + 1) / 2;
                int availW = getWidth() - LABEL_W - 4;
                int bw = Math.max(26, Math.min(BAY_W, availW / Math.max(1, top)));
                int lotW = bw * top;
                int lotH = BAY_H * 2 + LANE;
                int x0 = LABEL_W;
                // floor label
                g2.setFont(Theme.font(Font.BOLD, 12));
                g2.setColor(Theme.TEXT);
                g2.drawString(ParkingService.floorName(floor), 0, y + lotH / 2 - 2);
                g2.setFont(Theme.font(Font.PLAIN, 11));
                g2.setColor(Theme.MUTED);
                long freeN = list.stream().filter(s -> s.getStatus() == SlotStatus.AVAILABLE).count();
                g2.drawString(freeN + " free", 0, y + lotH / 2 + 13);
                // asphalt
                g2.setColor(asphalt);
                g2.fillRoundRect(x0 - 6, y - 6, lotW + 12, lotH + 12, 14, 14);
                // lane dashes
                int laneY = y + BAY_H + LANE / 2;
                g2.setColor(new Color(0xFACC15));
                g2.setStroke(new java.awt.BasicStroke(1.6f, java.awt.BasicStroke.CAP_BUTT, java.awt.BasicStroke.JOIN_MITER,
                        10, new float[]{9, 7}, 0));
                g2.drawLine(x0, laneY, x0 + lotW, laneY);
                g2.setStroke(new java.awt.BasicStroke(1f));
                // bays
                for (int i = 0; i < list.size(); i++) {
                    boolean topRow = i < top;
                    int col = topRow ? i : i - top;
                    int bx = x0 + col * bw;
                    int by = topRow ? y : y + BAY_H + LANE;
                    drawBay(g2, list.get(i), bx, by, bw, BAY_H, topRow);
                }
                // painted lines
                g2.setColor(paint);
                g2.setStroke(new java.awt.BasicStroke(1.8f));
                for (int row = 0; row < 2; row++) {
                    int by = row == 0 ? y : y + BAY_H + LANE;
                    int cnt = row == 0 ? top : list.size() - top;
                    for (int c = 0; c <= cnt; c++) g2.drawLine(x0 + c * bw, by, x0 + c * bw, by + BAY_H);
                    int edge = row == 0 ? by : by + BAY_H;
                    g2.drawLine(x0, edge, x0 + cnt * bw, edge);
                }
                g2.setStroke(new java.awt.BasicStroke(1f));
                y += lotH + 26;
            }
            // legend
            int lx = 0;
            y -= 6;
            g2.setFont(Theme.font(Font.PLAIN, 12));
            String[] names = {"Free", "Occupied", "Reserved", "Out of service"};
            Color[] cols = {Theme.SUCCESS, new Color(0x2563EB), Theme.WARN, Theme.MUTED};
            for (int i = 0; i < names.length; i++) {
                g2.setColor(cols[i]);
                g2.fillRoundRect(lx, y, 12, 12, 4, 4);
                g2.setColor(Theme.MUTED);
                g2.drawString(names[i], lx + 18, y + 11);
                lx += 32 + g2.getFontMetrics().stringWidth(names[i]);
            }
            g2.dispose();
        }

        private void drawBay(Graphics2D g2, ParkingSlot s, int x, int y, int w, int h, boolean topRow) {
            switch (s.getStatus()) {
                case OCCUPIED -> {
                    String key = s.getId();
                    Color body = carColors[Math.abs(key.hashCode()) % carColors.length];
                    drawVehicle(g2, s.getType(), x, y, w, h, body, topRow);
                }
                case RESERVED -> {
                    g2.setColor(new Color(0xFACC15));
                    g2.setStroke(new java.awt.BasicStroke(3f));
                    java.awt.Shape old = g2.getClip();
                    g2.clipRect(x + 2, y + 2, w - 4, h - 4);
                    for (int k = -h; k < w + h; k += 11) g2.drawLine(x + k, y + h, x + k + h, y);
                    g2.setClip(old);
                    g2.setStroke(new java.awt.BasicStroke(1f));
                    g2.setColor(new Color(0x3A404B));
                    g2.fillRoundRect(x + w / 2 - 8, y + h / 2 - 8, 16, 16, 6, 6);
                    g2.setColor(new Color(0xFACC15));
                    g2.setFont(Theme.font(Font.BOLD, 11));
                    g2.drawString("R", x + w / 2 - 3, y + h / 2 + 4);
                }
                case MAINTENANCE -> {
                    g2.setColor(new Color(255, 255, 255, 40));
                    g2.fillRect(x + 1, y + 1, w - 2, h - 2);
                    // traffic cone
                    int cx = x + w / 2, cy = y + h / 2;
                    g2.setColor(new Color(0xF97316));
                    g2.fillPolygon(new int[]{cx - 8, cx + 8, cx}, new int[]{cy + 9, cy + 9, cy - 11}, 3);
                    g2.setColor(Color.WHITE);
                    g2.fillRect(cx - 5, cy - 1, 10, 3);
                    g2.setColor(new Color(0x7C2D12));
                    g2.fillRoundRect(cx - 10, cy + 8, 20, 4, 3, 3);
                }
                default -> {
                    g2.setColor(new Color(0x34D399));
                    g2.setFont(Theme.font(Font.BOLD, 15));
                    int tw = g2.getFontMetrics().stringWidth("P");
                    g2.drawString("P", x + (w - tw) / 2, y + h / 2 + 5);
                }
            }
        }

        /** Simple top-down vehicle; nose points toward the lane. */
        private void drawVehicle(Graphics2D g2, VehicleType t, int x, int y, int w, int h, Color body, boolean topRow) {
            double cx = x + w / 2.0;
            double bw = t == VehicleType.BIKE ? w * 0.28 : w * 0.62;
            double bh = t == VehicleType.TRUCK ? h * 0.9 : t == VehicleType.BIKE ? h * 0.66 : h * 0.78;
            double top = y + (h - bh) / 2.0;
            if (t == VehicleType.BIKE) {
                g2.setColor(new Color(0x111827));
                g2.fill(new java.awt.geom.RoundRectangle2D.Double(cx - 2, top, 4, bh, 4, 4));
                g2.setColor(body);
                g2.fill(new java.awt.geom.RoundRectangle2D.Double(cx - bw / 2, top + bh * 0.28, bw, bh * 0.4, 6, 6));
                g2.setColor(new Color(0x111827));
                g2.fill(new java.awt.geom.Rectangle2D.Double(cx - 8, topRow ? top + bh * 0.78 : top + bh * 0.12, 16, 3));
                return;
            }
            // wheels
            g2.setColor(new Color(0x111827));
            double ww = 4, wh = bh * 0.2;
            for (double wy : new double[]{top + bh * 0.14, top + bh * 0.66}) {
                g2.fill(new java.awt.geom.RoundRectangle2D.Double(cx - bw / 2 - 2, wy, ww, wh, 2, 2));
                g2.fill(new java.awt.geom.RoundRectangle2D.Double(cx + bw / 2 - 2, wy, ww, wh, 2, 2));
            }
            g2.setColor(body);
            g2.fill(new java.awt.geom.RoundRectangle2D.Double(cx - bw / 2, top, bw, bh, 12, 12));
            // glass: windscreen toward the lane, rear window away
            g2.setColor(new Color(0x0B1220, false));
            double gh = bh * 0.2;
            double front = topRow ? top + bh - bh * 0.42 : top + bh * 0.22;
            double rear = topRow ? top + bh * 0.16 : top + bh - bh * 0.32;
            g2.fill(new java.awt.geom.RoundRectangle2D.Double(cx - bw * 0.38, front, bw * 0.76, gh, 5, 5));
            g2.fill(new java.awt.geom.RoundRectangle2D.Double(cx - bw * 0.34, rear, bw * 0.68, bh * 0.13, 4, 4));
            // roof highlight
            g2.setColor(new Color(255, 255, 255, 45));
            double roofY = topRow ? top + bh * 0.34 : top + bh * 0.42;
            g2.fill(new java.awt.geom.RoundRectangle2D.Double(cx - bw * 0.3, roofY, bw * 0.6, bh * 0.2, 6, 6));
            if (t == VehicleType.EV) {
                g2.setColor(new Color(0x34D399));
                g2.fillOval((int) cx - 3, (int) (top + bh / 2) - 3, 6, 6);
            }
        }
    }
}
