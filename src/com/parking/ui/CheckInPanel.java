package com.parking.ui;

import com.parking.exception.ParkingException;
import com.parking.model.Ticket;
import com.parking.model.User;
import com.parking.model.VehicleType;
import com.parking.service.ParkingService;
import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

/*
 * CheckInPanel - gaadi andar aane par entry karne ka form. (FR-09 se FR-15)
 * Attendant plate, type, owner naam, phone bharta hai -> "Check In" dabata hai.
 * Asli kaam ParkingService.checkIn() karta hai (validation, bay dhundna, ticket banana).
 * Ye panel sirf form dikhata hai aur galti aaye to message dikhata hai.
 */
public class CheckInPanel extends BasePanel {

    private final ParkingService parking;
    private final User user;                          // kaun staff ticket kaat raha hai

    private final JTextField plateField = new JTextField(15);
    private final JComboBox<VehicleType> typeBox = new JComboBox<>(VehicleType.values());
    private final JTextField ownerField = new JTextField(15);
    private final JTextField phoneField = new JTextField(15);
    private final JLabel availabilityLabel = new JLabel(" ");   // "Free bays: Car 5 | Bike 3 ..."

    public CheckInPanel(ParkingService parking, User user) {
        this.parking = parking;
        this.user = user;

        setLayout(new BorderLayout());
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("New vehicle entry"));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 8, 8, 8);
        c.anchor = GridBagConstraints.WEST;

        addRow(form, c, 0, "Vehicle Number (e.g. WB02AB1234)", plateField);
        addRow(form, c, 1, "Vehicle Type", typeBox);
        addRow(form, c, 2, "Owner Name", ownerField);
        addRow(form, c, 3, "Phone (10 digits)", phoneField);

        JButton checkInButton = new JButton("Check In");
        checkInButton.addActionListener(e -> doCheckIn());
        c.gridx = 1; c.gridy = 4;
        form.add(checkInButton, c);

        c.gridx = 0; c.gridy = 5; c.gridwidth = 2;
        form.add(availabilityLabel, c);

        // Form ko upar-left me rakhne ke liye ek wrapper panel
        JPanel wrapper = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));
        wrapper.add(form);
        add(wrapper, BorderLayout.NORTH);
    }

    // Form me ek row jodta hai: label + input field
    private void addRow(JPanel form, GridBagConstraints c, int row, String text, java.awt.Component field) {
        c.gridx = 0;
        c.gridy = row;
        c.gridwidth = 1;
        form.add(new JLabel(text), c);
        c.gridx = 1;
        form.add(field, c);
    }

    // "Check In" button ka kaam
    private void doCheckIn() {
        try {
            Ticket ticket = parking.checkIn(plateField.getText(), (VehicleType) typeBox.getSelectedItem(),
                    ownerField.getText(), phoneField.getText(), user.getUsername());

            // Sab sahi raha: ticket dikhao aur form saaf karo
            JOptionPane.showMessageDialog(this, TicketText.ticket(ticket), "Ticket Issued",
                    JOptionPane.INFORMATION_MESSAGE);
            plateField.setText("");
            ownerField.setText("");
            phoneField.setText("");
            refresh();
        } catch (ParkingException e) {
            // Koi bhi galti (invalid plate, duplicate, parking full...) yahin pakdi jati hai
            JOptionPane.showMessageDialog(this, e.getMessage(), "Cannot check in", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Live availability: har type ke kitne bay khaali hain
    @Override
    public void refresh() {
        String text = "Free bays now:  ";
        for (VehicleType type : VehicleType.values()) {
            text += type.getLabel() + " " + parking.countFree(type) + "     ";
        }
        availabilityLabel.setText(text);
    }
}
