package com.parking.ui;

import com.parking.model.Ticket;
import com.parking.model.Vehicle;
import com.parking.service.ParkingService;
import com.parking.util.Format;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

/*
 * HistoryPanel - ab tak ke saare tickets ki table + search box. (FR-25, FR-26)
 * Search box me likhte hi table filter ho jati hai (plate, owner, ticket no ya bay se).
 * Sabse naya ticket sabse upar dikhta hai.
 */
public class HistoryPanel extends BasePanel {

    private final ParkingService parking;
    private final JTextField searchField = new JTextField(22);
    private final DefaultTableModel tableModel = newModel(
            "Ticket", "Vehicle", "Type", "Owner", "Bay", "Entry", "Exit", "Fee", "Payment");

    public HistoryPanel(ParkingService parking) {
        this.parking = parking;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Search (plate / owner / ticket / bay):"));
        top.add(searchField);
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(new JTable(tableModel)), BorderLayout.CENTER);

        // DocumentListener: text box me jab bhi kuch type ya delete ho, table dobara bharo
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { refresh(); }

            @Override
            public void removeUpdate(DocumentEvent e) { refresh(); }

            @Override
            public void changedUpdate(DocumentEvent e) { refresh(); }
        });
    }

    @Override
    public void refresh() {
        String q = searchField.getText().trim().toLowerCase();
        List<Ticket> all = parking.getTickets();
        tableModel.setRowCount(0);

        // Peeche se aage loop: naya ticket pehle (list me naye tickets end me jode jaate hain)
        for (int i = all.size() - 1; i >= 0; i--) {
            Ticket t = all.get(i);
            Vehicle v = t.getVehicle();

            // Search text in chaaron me se kisi me mile to row dikhao
            String searchable = (t.getId() + " " + v.getPlate() + " " + v.getOwnerName() + " " + t.getSlotId())
                    .toLowerCase();
            if (!q.isEmpty() && !searchable.contains(q)) {
                continue;
            }

            String fee = t.isActive() ? "-" : Format.money(t.getFee());
            String payment = t.isActive() ? "Inside" : t.getPaymentMethod();
            tableModel.addRow(new Object[]{t.getId(), v.getPlate(), v.getType().getLabel(), v.getOwnerName(),
                    t.getSlotId(), Format.time(t.getEntryTime()), Format.time(t.getExitTime()), fee, payment});
        }
    }
}
