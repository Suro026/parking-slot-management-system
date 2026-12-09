package com.parking.ui;

import com.parking.model.VehicleType;
import com.parking.service.ParkingService;
import com.parking.service.ReportService;
import com.parking.util.Format;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/*
 * DashboardPanel - pehla page: ek nazar me poori parking ki halat. (FR-05, FR-15)
 * Upar 4 cards: Total bays, Occupied, Free, Aaj ki kamai.
 * Neeche table: har vehicle type ke kitne bay total / free / occupied hain.
 * Saara hisaab ParkingService aur ReportService se aata hai, yahan sirf dikhaya jata hai.
 */
public class DashboardPanel extends BasePanel {

    private final ParkingService parking;
    private final ReportService report;

    // 4 cards ke value wale labels (refresh me inka text badlega)
    private final JLabel totalValue = new JLabel("0");
    private final JLabel occupiedValue = new JLabel("0");
    private final JLabel freeValue = new JLabel("0");
    private final JLabel revenueValue = new JLabel("Rs 0");

    private final DefaultTableModel tableModel = newModel("Vehicle Type", "Total Bays", "Free", "Occupied");

    public DashboardPanel(ParkingService parking, ReportService report) {
        this.parking = parking;
        this.report = report;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Upar 4 cards ek row me (GridLayout: 1 row, 4 columns)
        JPanel cards = new JPanel(new GridLayout(1, 4, 12, 0));
        cards.add(makeCard("Total Bays", totalValue, new Color(219, 234, 254)));
        cards.add(makeCard("Occupied", occupiedValue, new Color(254, 202, 202)));
        cards.add(makeCard("Free", freeValue, new Color(187, 247, 208)));
        cards.add(makeCard("Today's Revenue", revenueValue, new Color(254, 240, 138)));
        add(cards, BorderLayout.NORTH);

        // Neeche availability table
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBorder(BorderFactory.createTitledBorder("Availability by vehicle type"));
        tablePanel.add(new JScrollPane(new JTable(tableModel)), BorderLayout.CENTER);
        add(tablePanel, BorderLayout.CENTER);
    }

    // Ek card banata hai: upar chhota title, neeche bada number
    private JPanel makeCard(String title, JLabel valueLabel, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(color);
        card.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 28));
        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    // Tab khulte hi ye chalta hai: naye numbers bhar do
    @Override
    public void refresh() {
        int total = parking.getSlots().size();
        int occupied = parking.countOccupied();
        totalValue.setText(String.valueOf(total));
        occupiedValue.setText(String.valueOf(occupied));
        freeValue.setText(String.valueOf(total - occupied));
        revenueValue.setText(Format.money(report.todaysRevenue()));

        // Table: har VehicleType ke liye ek row (VehicleType.values() = [CAR, BIKE, TRUCK])
        tableModel.setRowCount(0);                       // purani rows hata do
        for (VehicleType type : VehicleType.values()) {
            int typeTotal = parking.countTotal(type);
            int typeFree = parking.countFree(type);
            tableModel.addRow(new Object[]{type.getLabel(), typeTotal, typeFree, typeTotal - typeFree});
        }
    }
}
