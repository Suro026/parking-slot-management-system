package com.parking.ui;

import com.parking.service.ReportService;
import com.parking.util.Format;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;

/*
 * ReportsPanel - kamai ka summary report. (FR-28)
 * 4 numbers dikhata hai: total kamai, complete tickets, abhi andar kitni gaadiyan, average fee.
 * (Charts aur graph future work me hain.)
 */
public class ReportsPanel extends BasePanel {

    private final ReportService report;

    private final JLabel revenueValue = new JLabel();
    private final JLabel completedValue = new JLabel();
    private final JLabel insideValue = new JLabel();
    private final JLabel averageValue = new JLabel();

    public ReportsPanel(ReportService report) {
        this.report = report;
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 4 rows, 2 columns: (naam, value)
        JPanel grid = new JPanel(new GridLayout(4, 2, 10, 18));
        grid.setBorder(BorderFactory.createTitledBorder("Summary"));
        addLine(grid, "Total revenue", revenueValue);
        addLine(grid, "Completed tickets", completedValue);
        addLine(grid, "Vehicles inside now", insideValue);
        addLine(grid, "Average fee per ticket", averageValue);
        add(grid, BorderLayout.NORTH);
    }

    private void addLine(JPanel grid, String name, JLabel value) {
        JLabel nameLabel = new JLabel("  " + name);
        nameLabel.setFont(new Font("SansSerif", Font.PLAIN, 16));
        value.setFont(new Font("SansSerif", Font.BOLD, 18));
        grid.add(nameLabel);
        grid.add(value);
    }

    @Override
    public void refresh() {
        revenueValue.setText(Format.money(report.totalRevenue()));
        completedValue.setText(String.valueOf(report.completedCount()));
        insideValue.setText(String.valueOf(report.activeCount()));
        averageValue.setText(Format.money(report.averageFee()));
    }
}
