package com.parking.ui;

import com.parking.exception.ParkingException;
import com.parking.model.Ticket;
import com.parking.model.Vehicle;
import com.parking.service.ParkingService;
import com.parking.util.Format;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/*
 * CheckOutPanel - gaadi bahar jaane par: dhundo, fee dekho, payment lo, receipt do. (FR-16 se FR-20)
 * Flow: search box -> table me andar wali gaadiyan -> row select karo -> fee dikhti hai
 *       -> payment method chuno -> "Check Out" dabao -> receipt popup, bay khaali.
 */
public class CheckOutPanel extends BasePanel {

    private final ParkingService parking;

    private final JTextField searchField = new JTextField(18);
    private final DefaultTableModel tableModel = newModel("Ticket", "Vehicle", "Type", "Bay", "Entry Time", "Fee till now");
    private final JTable table = new JTable(tableModel);
    private final JComboBox<String> paymentBox = new JComboBox<>(new String[]{"Cash", "UPI", "Card"});
    private final JLabel feeLabel = new JLabel("Select a vehicle from the list");

    // Table me dikh rahe tickets ki list (row number se Ticket nikalne ke liye)
    private List<Ticket> shown = new ArrayList<>();

    public CheckOutPanel(ParkingService parking) {
        this.parking = parking;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // ---- upar: search ----
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Vehicle number or ticket no:"));
        top.add(searchField);
        JButton searchButton = new JButton("Search");
        searchButton.addActionListener(e -> refresh());
        searchField.addActionListener(e -> refresh());       // Enter dabane par bhi search
        top.add(searchButton);
        add(top, BorderLayout.NORTH);

        // ---- beech me: andar wali gaadiyon ki table ----
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);   // ek baar me ek row
        table.getSelectionModel().addListSelectionListener(e -> showFee());
        add(new JScrollPane(table), BorderLayout.CENTER);

        // ---- neeche: fee, payment, button ----
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
        feeLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        bottom.add(feeLabel);
        bottom.add(new JLabel("Payment:"));
        paymentBox.setPrototypeDisplayValue("Cash    ");   // dropdown ko thoda chauda rakhne ke liye
        bottom.add(paymentBox);
        JButton checkOutButton = new JButton("Check Out");
        checkOutButton.addActionListener(e -> doCheckOut());
        bottom.add(checkOutButton);
        add(bottom, BorderLayout.SOUTH);
    }

    // Table ko search ke hisaab se bharo
    @Override
    public void refresh() {
        shown = parking.searchActive(searchField.getText());   // khaali text = saari active gaadiyan
        tableModel.setRowCount(0);
        LocalDateTime now = LocalDateTime.now();
        for (Ticket t : shown) {
            Vehicle v = t.getVehicle();
            tableModel.addRow(new Object[]{t.getId(), v.getPlate(), v.getType().getLabel(), t.getSlotId(),
                    Format.time(t.getEntryTime()), Format.money(parking.calculateFee(t, now))});
        }
        feeLabel.setText("Select a vehicle from the list");
    }

    // Row select hote hi us gaadi ki abhi tak ki fee dikhao
    private void showFee() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= shown.size()) {
            return;
        }
        Ticket t = shown.get(row);
        feeLabel.setText("Fee to pay: " + Format.money(parking.calculateFee(t, LocalDateTime.now())));
    }

    // "Check Out" button ka kaam
    private void doCheckOut() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= shown.size()) {
            JOptionPane.showMessageDialog(this, "Please select a vehicle first.");
            return;
        }
        try {
            Ticket done = parking.checkOut(shown.get(row).getId(), (String) paymentBox.getSelectedItem());
            JOptionPane.showMessageDialog(this, TicketText.receipt(done), "Receipt",
                    JOptionPane.INFORMATION_MESSAGE);
            searchField.setText("");
            refresh();
        } catch (ParkingException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Cannot check out", JOptionPane.ERROR_MESSAGE);
        }
    }
}
