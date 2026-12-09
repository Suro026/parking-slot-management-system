package com.parking.ui;

import com.parking.exception.AuthenticationException;
import com.parking.model.User;
import com.parking.service.AuthService;
import com.parking.service.ParkingService;
import com.parking.service.ReportService;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/*
 * LoginFrame - sabse pehli window (login screen).
 * Kaam: username/password lena, AuthService se check karwana,
 *       sahi ho to MainFrame kholna; galat ho to red message dikhana.
 * JFrame = Swing ki ek window.
 */
public class LoginFrame extends JFrame {

    private final ParkingService parking;
    private final AuthService auth;
    private final ReportService report;

    private final JTextField usernameField = new JTextField(16);
    private final JPasswordField passwordField = new JPasswordField(16);   // password ke dots dikhte hain
    private final JLabel messageLabel = new JLabel(" ");                  // error message yahan dikhega
    private final JButton loginButton = new JButton("Login");

    public LoginFrame(ParkingService parking, AuthService auth, ReportService report) {
        super("ParkEase - Login");
        this.parking = parking;
        this.auth = auth;
        this.report = report;

        // Form ko GridBagLayout me rakha hai (rows aur columns jaisa layout)
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(javax.swing.BorderFactory.createEmptyBorder(25, 35, 25, 35));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.anchor = GridBagConstraints.WEST;

        JLabel title = new JLabel("ParkEase");
        title.setFont(new Font("SansSerif", Font.BOLD, 28));
        c.gridx = 0; c.gridy = 0; c.gridwidth = 2;
        form.add(title, c);

        JLabel subtitle = new JLabel("Parking Slot Management System");
        c.gridy = 1;
        form.add(subtitle, c);

        c.gridwidth = 1;
        c.gridx = 0; c.gridy = 2;
        form.add(new JLabel("Username"), c);
        c.gridx = 1;
        form.add(usernameField, c);

        c.gridx = 0; c.gridy = 3;
        form.add(new JLabel("Password"), c);
        c.gridx = 1;
        form.add(passwordField, c);

        messageLabel.setForeground(Color.RED);
        messageLabel.setPreferredSize(new java.awt.Dimension(260, 20));   // lamba error message bhi poora dikhe, isliye jagah pehle se rakh di
        c.gridx = 0; c.gridy = 4; c.gridwidth = 2;
        form.add(messageLabel, c);

        c.gridy = 5;
        form.add(loginButton, c);

        // Button dabane par ya Enter dabane par attemptLogin() chalega
        loginButton.addActionListener(e -> attemptLogin());
        passwordField.addActionListener(e -> attemptLogin());

        add(form);
        setDefaultCloseOperation(EXIT_ON_CLOSE);   // window band = program band
        pack();                                    // size apne aap components ke hisaab se
        setLocationRelativeTo(null);               // screen ke beech me
    }

    // Login button ka kaam
    public void attemptLogin() {
        try {
            String password = new String(passwordField.getPassword());
            User user = auth.login(usernameField.getText(), password);   // galat ho to exception

            // Login sahi: main window kholo aur ye window band karo
            new MainFrame(parking, auth, report, user).setVisible(true);
            dispose();
        } catch (AuthenticationException e) {
            messageLabel.setText(e.getMessage());     // red message dikhao
            passwordField.setText("");                // password box khaali kar do
        }
    }

    // Neeche ke getters testing ke liye hain (test program button dabakar check karta hai)
    public JTextField getUsernameField() { return usernameField; }
    public JPasswordField getPasswordField() { return passwordField; }
    public JLabel getMessageLabel() { return messageLabel; }
    public JButton getLoginButton() { return loginButton; }
}
