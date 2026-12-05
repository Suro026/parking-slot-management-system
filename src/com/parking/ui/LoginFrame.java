package com.parking.ui;

import com.parking.exception.AuthenticationException;
import com.parking.model.User;
import com.parking.model.VehicleType;
import com.parking.service.AuthService;
import com.parking.ui.widgets.FancyButton;
import com.parking.ui.widgets.StyledField;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RadialGradientPaint;
import java.awt.geom.Point2D;
import java.util.function.Consumer;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Timer;
import javax.swing.WindowConstants;
import javax.swing.border.EmptyBorder;

/** Sign-in screen with an animated parking-lot illustration. */
public class LoginFrame extends JFrame {

    private final StyledField user = new StyledField("Username");
    private final StyledField.Password pass = new StyledField.Password();
    private final JLabel error = Ui.label(" ", 13, Font.PLAIN, Theme.DANGER);
    private final AuthService auth;

    public LoginFrame(AuthService auth, Consumer<User> onSuccess) {
        super("Parking Slot Management System");
        this.auth = auth;
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(1000, 640);
        setResizable(false);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.add(new Hero(), BorderLayout.WEST);
        root.add(buildForm(onSuccess), BorderLayout.CENTER);
        setContentPane(root);
    }

    private JPanel buildForm(Consumer<User> onSuccess) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Color.WHITE);
        p.setBorder(new EmptyBorder(30, 56, 30, 56));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0; c.weightx = 1; c.fill = GridBagConstraints.HORIZONTAL; c.insets = new Insets(0, 0, 8, 0);
        c.gridy = 0; p.add(Ui.label("Welcome back", 30, Font.BOLD, Theme.TEXT), c);
        c.gridy = 1; c.insets = new Insets(0, 0, 30, 0);
        p.add(Ui.label("Sign in to manage your parking lot.", 14, Font.PLAIN, Theme.MUTED), c);
        c.insets = new Insets(0, 2, 6, 0);
        c.gridy = 2; p.add(Ui.label("USERNAME", 11, Font.BOLD, Theme.MUTED), c);
        c.insets = new Insets(0, 0, 18, 0);
        c.gridy = 3; p.add(user, c);
        c.insets = new Insets(0, 2, 6, 0);
        c.gridy = 4; p.add(Ui.label("PASSWORD", 11, Font.BOLD, Theme.MUTED), c);
        c.insets = new Insets(0, 0, 8, 0);
        c.gridy = 5; p.add(pass, c);
        c.gridy = 6; c.insets = new Insets(0, 2, 14, 0); p.add(error, c);
        FancyButton go = new FancyButton("Sign in", FancyButton.Kind.ACCENT);
        go.setPreferredSize(new Dimension(100, 48));
        c.gridy = 7; c.insets = new Insets(0, 0, 26, 0); p.add(go, c);
        c.gridy = 8; c.insets = new Insets(0, 0, 0, 0);
        JLabel credit = Ui.label("<html>Mini Project • OOP &amp; Java Lab (PCC-CS593)<br>Surajit Sadhukhan • Roll 12130824021</html>",
                12, Font.PLAIN, Theme.MUTED);
        p.add(credit, c);

        Runnable attempt = () -> {
            try {
                User u = auth.login(user.getText(), new String(pass.getPassword()));
                dispose();
                onSuccess.accept(u);
            } catch (AuthenticationException ex) {
                error.setText(ex.getMessage());
                pass.setText("");
                pass.requestFocusInWindow();
            }
        };
        go.addActionListener(e -> attempt.run());
        pass.addActionListener(e -> attempt.run());
        user.addActionListener(e -> pass.requestFocusInWindow());
        getRootPane().setDefaultButton(go);
        return p;
    }

    /** Left side: gradient, brand and a road with moving cars. */
    private static final class Hero extends JComponent {
        private double offset;

        Hero() {
            setPreferredSize(new Dimension(470, 640));
            new Timer(16, e -> { offset += 1.6; repaint(); }).start();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Ui.aa(g);
            int w = getWidth(), h = getHeight();
            g2.setPaint(new GradientPaint(0, 0, new Color(0x312E81), w, h, new Color(0x6D28D9)));
            g2.fillRect(0, 0, w, h);
            g2.setPaint(new RadialGradientPaint(new Point2D.Float(w * 0.85f, h * 0.1f), w * 0.7f,
                    new float[]{0f, 1f}, new Color[]{new Color(255, 255, 255, 60), new Color(255, 255, 255, 0)}));
            g2.fillRect(0, 0, w, h);

            // logo
            g2.setColor(new Color(255, 255, 255, 235));
            g2.fillRoundRect(48, 52, 58, 58, 18, 18);
            g2.setColor(new Color(0x4F46E5));
            g2.setFont(Theme.font(Font.BOLD, 40));
            g2.drawString("P", 66, 98);
            g2.setColor(Color.WHITE);
            g2.setFont(Theme.font(Font.BOLD, 38));
            g2.drawString("Parking", 48, 190);
            g2.drawString("made simple.", 48, 236);
            g2.setFont(Theme.font(Font.PLAIN, 15));
            g2.setColor(new Color(255, 255, 255, 200));
            g2.drawString("Slots, tickets, billing and reports", 48, 272);
            g2.drawString("in one beautiful dashboard.", 48, 296);

            // feature pills
            String[] pills = {"Live slot map", "Smart billing", "Reports"};
            int px = 48;
            g2.setFont(Theme.font(Font.BOLD, 12));
            for (String s : pills) {
                int tw = g2.getFontMetrics().stringWidth(s) + 26;
                g2.setColor(new Color(255, 255, 255, 40));
                g2.fillRoundRect(px, 330, tw, 30, 30, 30);
                g2.setColor(Color.WHITE);
                g2.drawString(s, px + 13, 350);
                px += tw + 10;
            }

            // parking bays
            int baseY = h - 230;
            g2.setColor(new Color(255, 255, 255, 40));
            for (int i = 0; i < 6; i++) {
                int bx = 30 + i * 68;
                g2.fillRoundRect(bx, baseY, 3, 92, 3, 3);
                if (i == 5) continue;
                VehicleType t = VehicleType.values()[i % 4];
                if (i != 2) Icons.paintVehicle(g2, t, bx + 12, baseY + 24, 52, 36, new Color(255, 255, 255, 215), new Color(0x4C1D95));
            }
            g2.fillRoundRect(30 + 5 * 68, baseY, 3, 92, 3, 3);

            // road
            g2.setColor(new Color(15, 10, 50, 150));
            g2.fillRect(0, h - 120, w, 120);
            g2.setColor(new Color(255, 255, 255, 90));
            for (double x = -60 + (offset % 60); x < w; x += 60) g2.fillRoundRect((int) x, h - 62, 30, 4, 4, 4);
            // moving cars
            double span = w + 240;
            double x1 = (offset * 2.2) % span - 120;
            double x2 = w - ((offset * 1.5 + 300) % span) + 120;
            Icons.paintVehicle(g2, VehicleType.CAR, x1, h - 108, 78, 48, new Color(0xFBBF24), new Color(0x4C1D95));
            Icons.paintVehicle(g2, VehicleType.EV, x2 - 78, h - 52, 78, 48, new Color(0x34D399), new Color(0x4C1D95));
            g2.dispose();
        }
    }
}
