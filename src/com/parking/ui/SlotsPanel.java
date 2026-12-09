package com.parking.ui;

import com.parking.exception.ParkingException;
import com.parking.model.ParkingSlot;
import com.parking.model.User;
import com.parking.model.VehicleType;
import com.parking.service.ParkingService;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.TreeSet;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;

/*
 * SlotsPanel - Slot Map page. (FR-07, FR-31, FR-32, FR-24)
 * Har floor ka alag section dikhta hai, usme har bay ek rangeen dabba hai:
 *     HARA = khaali bay,  LAAL = bhara hua bay (gaadi ka number likha hota hai).
 * Neeche "Add Bay" aur "Delete Bay" buttons sirf ADMIN ko dikhte hain.
 */
public class SlotsPanel extends BasePanel {

    private final ParkingService parking;

    private final JPanel mapPanel = new JPanel();                       // jisme floors ke dabbe aate hain
    private final JComboBox<String> deleteBox = new JComboBox<>();      // delete ke liye bay id ki list

    public SlotsPanel(ParkingService parking, User user) {
        this.parking = parking;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // Upar legend (rang ka matlab)
        JPanel legend = new JPanel(new FlowLayout(FlowLayout.LEFT));
        legend.add(colorBox(new Color(187, 247, 208), "Free"));
        legend.add(colorBox(new Color(254, 202, 202), "Occupied"));
        add(legend, BorderLayout.NORTH);

        // Beech me map (scroll ho sakta hai agar bay zyada ho)
        mapPanel.setLayout(new BoxLayout(mapPanel, BoxLayout.Y_AXIS));
        add(new JScrollPane(mapPanel), BorderLayout.CENTER);

        // Neeche admin controls: sirf admin ke liye add kiye jate hain
        if (user.canAdminister()) {
            add(buildAdminControls(), BorderLayout.SOUTH);
        }
    }

    // Admin ke buttons: Add Bay aur Delete Bay
    private JPanel buildAdminControls() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        p.setBorder(BorderFactory.createTitledBorder("Admin: manage bays"));

        JSpinner floorSpinner = new JSpinner(new SpinnerNumberModel(1, 0, 20, 1));   // floor number chunne ke liye
        JComboBox<VehicleType> typeBox = new JComboBox<>(VehicleType.values());
        JButton addButton = new JButton("Add Bay");
        addButton.addActionListener(e -> {
            try {
                int floor = (Integer) floorSpinner.getValue();
                ParkingSlot slot = parking.addSlot(floor, (VehicleType) typeBox.getSelectedItem());
                refresh();
                JOptionPane.showMessageDialog(this, "Bay " + slot.getId() + " added.");
            } catch (ParkingException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        JButton deleteButton = new JButton("Delete Bay");
        deleteButton.addActionListener(e -> {
            String id = (String) deleteBox.getSelectedItem();
            if (id == null) {
                return;
            }
            try {
                parking.deleteSlot(id);                    // bhara hua bay hoga to exception aayegi
                refresh();
            } catch (ParkingException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        p.add(new JLabel("Floor"));
        p.add(floorSpinner);
        p.add(new JLabel("Type"));
        p.add(typeBox);
        p.add(addButton);
        p.add(new JLabel("      Delete bay:"));
        deleteBox.setPrototypeDisplayValue("F1-C01    ");
        p.add(deleteBox);
        p.add(deleteButton);
        return p;
    }

    // Legend ka chhota rangeen label
    private JLabel colorBox(Color color, String text) {
        JLabel l = new JLabel(" " + text + " ", SwingConstants.CENTER);
        l.setOpaque(true);
        l.setBackground(color);
        l.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        return l;
    }

    @Override
    public void refresh() {
        mapPanel.removeAll();                  // purana map hata do
        deleteBox.removeAllItems();

        // Pehle saare alag-alag floor numbers nikalo (TreeSet = sorted aur bina repeat)
        TreeSet<Integer> floors = new TreeSet<>();
        for (ParkingSlot s : parking.getSlots()) {
            floors.add(s.getFloor());
        }

        // Har floor ke liye ek section banao
        for (int floor : floors) {
            JPanel section = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
            section.setBorder(BorderFactory.createTitledBorder("Floor " + floor));

            for (ParkingSlot s : parking.getSlots()) {
                if (s.getFloor() != floor) {
                    continue;                  // dusre floor ka bay chhod do
                }
                section.add(makeSlotBox(s));
                deleteBox.addItem(s.getId());
            }
            mapPanel.add(section);
        }
        mapPanel.revalidate();                 // layout dobara calculate karo
        mapPanel.repaint();                    // screen dobara banao
    }

    // Ek bay ka dabba: id, type, aur bhara ho to gaadi ka number
    private JLabel makeSlotBox(ParkingSlot s) {
        String second = s.isOccupied() ? s.getCurrentPlate() : "free";
        // HTML text se do line me likh sakte hain
        JLabel box = new JLabel("<html><center><b>" + s.getId() + "</b><br>"
                + s.getType().getLabel() + "<br>" + second + "</center></html>", SwingConstants.CENTER);
        box.setOpaque(true);
        box.setPreferredSize(new Dimension(105, 60));
        box.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        box.setBackground(s.isOccupied() ? new Color(254, 202, 202) : new Color(187, 247, 208));
        return box;
    }
}
