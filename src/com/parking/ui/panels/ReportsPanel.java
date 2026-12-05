package com.parking.ui.panels;

import com.parking.model.VehicleType;
import com.parking.ui.AppContext;
import com.parking.ui.BasePanel;
import com.parking.ui.Icons;
import com.parking.ui.Theme;
import com.parking.ui.Ui;
import com.parking.ui.widgets.AreaChart;
import com.parking.ui.widgets.BarChart;
import com.parking.ui.widgets.DonutChart;
import com.parking.ui.widgets.StatCard;
import com.parking.ui.widgets.StyledCombo;
import com.parking.util.Format;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.swing.JPanel;

/** Revenue and usage analytics. */
public class ReportsPanel extends BasePanel {

    private final StatCard total = new StatCard("Total revenue", Theme.ACCENT, Icons.nav("wallet", 20, Theme.MUTED));
    private final StatCard today = new StatCard("Today", Theme.SUCCESS, Icons.nav("reports", 20, Theme.MUTED));
    private final StatCard avgFee = new StatCard("Average fee", Theme.WARN, Icons.nav("check", 20, Theme.MUTED));
    private final StatCard avgStay = new StatCard("Average stay", Theme.INFO, Icons.nav("history", 20, Theme.MUTED));
    private final StyledCombo<String> range = new StyledCombo<>();
    private final AreaChart revenue = new AreaChart();
    private final BarChart hours = new BarChart();
    private final DonutChart mix = new DonutChart();
    private final JPanel mixLegend = Ui.clear(new GridLayout(0, 1, 0, 8));

    public ReportsPanel(AppContext ctx) {
        super(ctx);
        add(pageHeader("Reports", "How the lot is performing.", null), BorderLayout.NORTH);
        range.addItem("Last 7 days"); range.addItem("Last 14 days"); range.addItem("Last 30 days");
        range.setSelectedIndex(1);
        range.setPreferredSize(new Dimension(170, 40));
        range.addActionListener(e -> loadRevenue());
        revenue.setFormatter(v -> Format.money(v));
        hours.setColor(Theme.ACCENT);
        hours.setFormatter(v -> String.format("%.0f arrivals", v));

        JPanel page = Ui.clear(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH; c.insets = new Insets(0, 0, 16, 0);
        JPanel stats = Ui.clear(new GridLayout(1, 4, 16, 0));
        stats.add(total); stats.add(today); stats.add(avgFee); stats.add(avgStay);
        c.gridx = 0; c.gridy = 0; c.gridwidth = 2; c.weightx = 1;
        page.add(stats, c);

        JPanel revBody = Ui.clear(new BorderLayout(0, 8));
        JPanel tools = Ui.clear(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        tools.add(range);
        revBody.add(tools, BorderLayout.NORTH);
        revBody.add(revenue, BorderLayout.CENTER);
        c.gridwidth = 2; c.gridy = 1; c.weighty = 0.5;
        page.add(card("Revenue trend", "Daily collected fees", revBody), c);

        c.gridwidth = 1; c.gridy = 2; c.weightx = 0.6; c.insets = new Insets(0, 0, 0, 16);
        page.add(card("Arrivals by hour of day", "When customers come in", hours), c);
        JPanel mixBody = Ui.clear(new BorderLayout(0, 8));
        mixBody.add(mix, BorderLayout.CENTER);
        mixBody.add(mixLegend, BorderLayout.SOUTH);
        c.gridx = 1; c.weightx = 0.4; c.insets = new Insets(0, 0, 0, 0);
        page.add(card("Revenue by vehicle type", "Share of collected fees", mixBody), c);
        add(Ui.scroll(page), BorderLayout.CENTER);
    }

    private int days() {
        return switch ((String) range.getSelectedItem()) {
            case "Last 7 days" -> 7;
            case "Last 30 days" -> 30;
            default -> 14;
        };
    }

    private void loadRevenue() {
        List<String> l = new ArrayList<>();
        List<Double> v = new ArrayList<>();
        ctx.reports().revenueByDay(days()).forEach((d, x) -> { l.add(d.format(Format.DAY)); v.add(x); });
        revenue.setData(l, v);
    }

    @Override
    public void refresh() {
        var r = ctx.reports();
        total.set(Format.money(r.totalRevenue()), ctx.parking().getCompletedTickets().size() + " paid visits");
        today.setSpark(new ArrayList<>(r.revenueByDay(7).values()));
        today.set(Format.money(r.revenueOn(LocalDate.now())), "since midnight");
        avgFee.set(Format.money(r.averageFee()), "per visit");
        avgStay.set(Format.duration(Duration.ofMinutes((long) r.averageMinutes())), "per visit");
        loadRevenue();

        List<String> hl = new ArrayList<>();
        List<Double> hv = new ArrayList<>();
        int[] byHour = r.arrivalsByHour();
        for (int h = 0; h < 24; h++) { hl.add(String.valueOf(h)); hv.add((double) byHour[h]); }
        hours.setData(hl, hv);

        Map<VehicleType, Double> byType = r.revenueByType();
        List<Double> vals = new ArrayList<>();
        List<Color> cols = new ArrayList<>();
        mixLegend.removeAll();
        double sum = byType.values().stream().mapToDouble(Double::doubleValue).sum();
        for (VehicleType t : VehicleType.values()) {
            vals.add(byType.get(t));
            cols.add(Theme.typeColor(t));
            JPanel row = Ui.clear(new BorderLayout(8, 0));
            JPanel dot = new JPanel();
            dot.setBackground(Theme.typeColor(t));
            dot.setPreferredSize(new Dimension(10, 10));
            JPanel dw = Ui.clear(new GridBagLayout());
            dw.add(dot);
            row.add(dw, BorderLayout.WEST);
            row.add(Ui.label(t.getLabel(), 13, Font.PLAIN, Theme.TEXT), BorderLayout.CENTER);
            javax.swing.JLabel mv = Ui.label(Format.money(byType.get(t)), 13, Font.BOLD, Theme.TEXT);
            mv.setBorder(new javax.swing.border.EmptyBorder(0, 0, 0, 10));
            row.add(mv, BorderLayout.EAST);
            mixLegend.add(row);
        }
        mix.setData(vals, cols, Format.money(sum), "total");
        revalidate();
    }
}
