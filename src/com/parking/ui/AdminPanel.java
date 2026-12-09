package com.parking.ui;

import com.parking.exception.ParkingException;
import com.parking.model.User;
import com.parking.service.AuthService;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/*
 * AdminPanel - staff accounts manage karne ka page (sirf ADMIN ko dikhta hai). (FR-33, FR-34)
 * Table me saare users, neeche naya user jodne ka form, aur selected user delete karne ka button.
 * Rules (aakhri admin / khud ko delete na karna) AuthService me hain.
 */
public class AdminPanel extends BasePanel {

    private final AuthService auth;
    private final User currentUser;      // abhi login wala admin (khud ko delete karne se rokne ke liye)

    private final DefaultTableModel tableModel = newModel("Username", "Full Name", "Role");
    private final JTable table = new JTable(tableModel);

    private final JTextField usernameField = new JTextField(10);
    private final JTextField nameField = new JTextField(14);
    private final JPasswordField passwordField = new JPasswordField(10);
    private final JComboBox<String> roleBox = new JComboBox<>(new String[]{"Attendant", "Admin"});

    public AdminPanel(AuthService auth, User currentUser) {
        this.auth = auth;
        this.currentUser = currentUser;

        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        add(new JScrollPane(table), BorderLayout.CENTER);

        // ---- neeche: naya user form + delete button ----
        JPanel bottom = new JPanel(new BorderLayout());

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        form.setBorder(BorderFactory.createTitledBorder("Add staff account"));
        form.add(new JLabel("Username"));
        form.add(usernameField);
        form.add(new JLabel("Full name"));
        form.add(nameField);
        form.add(new JLabel("Password"));
        form.add(passwordField);
        form.add(roleBox);
        JButton addButton = new JButton("Add User");
        addButton.addActionListener(e -> addUser());
        form.add(addButton);
        bottom.add(form, BorderLayout.CENTER);

        JButton deleteButton = new JButton("Delete Selected User");
        deleteButton.addActionListener(e -> deleteUser());
        JPanel deletePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        deletePanel.add(deleteButton);
        bottom.add(deletePanel, BorderLayout.SOUTH);

        add(bottom, BorderLayout.SOUTH);
    }

    private void addUser() {
        try {
            boolean makeAdmin = roleBox.getSelectedItem().equals("Admin");
            auth.addUser(usernameField.getText(), nameField.getText(),
                    new String(passwordField.getPassword()), makeAdmin);
            usernameField.setText("");
            nameField.setText("");
            passwordField.setText("");
            refresh();
        } catch (ParkingException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Cannot add user", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteUser() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a user first.");
            return;
        }
        String username = (String) tableModel.getValueAt(row, 0);   // pehle column me username hai
        try {
            auth.deleteUser(username, currentUser.getUsername());
            refresh();
        } catch (ParkingException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Cannot delete user", JOptionPane.ERROR_MESSAGE);
        }
    }

    @Override
    public void refresh() {
        tableModel.setRowCount(0);
        for (User u : auth.getUsers()) {
            tableModel.addRow(new Object[]{u.getUsername(), u.getFullName(), u.getRole()});
        }
    }
}
