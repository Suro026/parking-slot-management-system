package com.parking.ui;

import com.parking.model.User;
import com.parking.service.AuthService;
import com.parking.service.ParkingService;
import com.parking.service.ReportService;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;

/*
 * MainFrame - login ke baad dikhne wali MAIN window.
 * Upar header (user ka naam + Logout), neeche JTabbedPane (tabs). Har tab ek alag page hai:
 *   Dashboard | Slot Map | Check-In | Check-Out | History | Reports | Administration (sirf admin)
 * Jab user tab badalta hai to us panel ka refresh() chalta hai taaki naya data dikhe.
 */
public class MainFrame extends JFrame {

    private final ParkingService parking;
    private final AuthService auth;
    private final ReportService report;
    private final User user;                         // abhi login kiya hua user

    private final JTabbedPane tabs = new JTabbedPane();

    public MainFrame(ParkingService parking, AuthService auth, ReportService report, User user) {
        super("ParkEase - Parking Slot Management System");
        this.parking = parking;
        this.auth = auth;
        this.report = report;
        this.user = user;

        // ---------- upar ka header ----------
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(30, 58, 138));                 // gehra neela
        header.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));

        JLabel title = new JLabel("ParkEase  |  Parking Slot Management");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        header.add(title, BorderLayout.WEST);

        JPanel right = new JPanel();
        right.setOpaque(false);                                       // header ka rang dikhne do
        JLabel who = new JLabel(user.getFullName() + "  (" + user.getRole() + ")   ");
        who.setForeground(Color.WHITE);
        JButton logout = new JButton("Logout");
        logout.addActionListener(e -> logout());
        right.add(who);
        right.add(logout);
        header.add(right, BorderLayout.EAST);

        // ---------- tabs (har page ek BasePanel hai) ----------
        tabs.addTab("Dashboard", new DashboardPanel(parking, report));
        tabs.addTab("Slot Map", new SlotsPanel(parking, user));
        tabs.addTab("Check-In", new CheckInPanel(parking, user));
        tabs.addTab("Check-Out", new CheckOutPanel(parking));
        tabs.addTab("History", new HistoryPanel(parking));
        tabs.addTab("Reports", new ReportsPanel(report));
        if (user.canAdminister()) {                                   // admin page sirf admin ko
            tabs.addTab("Administration", new AdminPanel(auth, user));
        }

        // Tab badalte hi us panel ka refresh() bulao
        tabs.addChangeListener(e -> refreshCurrentTab());

        add(header, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1000, 650);
        setLocationRelativeTo(null);
        refreshCurrentTab();
    }

    // Jo tab abhi khula hai uska data naya karo
    private void refreshCurrentTab() {
        BasePanel panel = (BasePanel) tabs.getSelectedComponent();
        if (panel != null) {
            panel.refresh();
        }
    }

    // Logout: ye window band karo aur wapas login window dikhao
    private void logout() {
        dispose();
        new LoginFrame(parking, auth, report).setVisible(true);
    }

    // Testing / screenshot ke liye: kisi tab ko seedha kholna
    public void selectTab(String title) {
        for (int i = 0; i < tabs.getTabCount(); i++) {
            if (tabs.getTitleAt(i).equals(title)) {
                tabs.setSelectedIndex(i);
            }
        }
    }
}
