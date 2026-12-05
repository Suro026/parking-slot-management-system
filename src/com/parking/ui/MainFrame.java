package com.parking.ui;

import com.parking.model.User;
import com.parking.service.AuthService;
import com.parking.service.ParkingService;
import com.parking.service.ReportService;
import com.parking.ui.panels.AdminPanel;
import com.parking.ui.panels.DashboardPanel;
import com.parking.ui.panels.EntryPanel;
import com.parking.ui.panels.ExitPanel;
import com.parking.ui.panels.HistoryPanel;
import com.parking.ui.panels.ReportsPanel;
import com.parking.ui.panels.SlotsPanel;
import com.parking.ui.widgets.Toast;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.Timer;
import javax.swing.WindowConstants;
import javax.swing.border.EmptyBorder;

/** Application shell: sectioned sidebar, breadcrumb bar and the page stack. */
public class MainFrame extends JFrame implements AppContext {

    private final ParkingService parking;
    private final AuthService auth;
    private final ReportService reports;
    private final User user;
    private final Runnable onLogout;
    private final Consumer<String> onThemeChange;

    private final CardLayout cards = new CardLayout();
    private final JPanel stage = new JPanel(cards);
    private final Map<String, BasePanel> pages = new LinkedHashMap<>();
    private final Map<String, NavItem> nav = new LinkedHashMap<>();
    private String current = "dashboard";
    private String clockText = "";

    public MainFrame(ParkingService parking, AuthService auth, ReportService reports, User user,
                     String startPage, Runnable onLogout, Consumer<String> onThemeChange) {
        super("ParkEase • Parking Slot Management System");
        this.parking = parking;
        this.auth = auth;
        this.reports = reports;
        this.user = user;
        this.onLogout = onLogout;
        this.onThemeChange = onThemeChange;
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(1340, 840);
        setMinimumSize(new Dimension(1140, 720));
        setLocationRelativeTo(null);

        stage.setBackground(Theme.BG);
        addPage("dashboard", "Dashboard", "dashboard", new DashboardPanel(this));
        addPage("slots", "Slot Map", "slots", new SlotsPanel(this));
        addPage("entry", "Check-In", "entry", new EntryPanel(this));
        addPage("exit", "Check-Out", "exit", new ExitPanel(this));
        addPage("history", "History", "history", new HistoryPanel(this));
        addPage("reports", "Reports", "reports", new ReportsPanel(this));
        if (user.canAdminister()) addPage("admin", "Administration", "admin", new AdminPanel(this));

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BG);
        root.add(buildSidebar(), BorderLayout.WEST);
        JPanel right = new JPanel(new BorderLayout());
        right.setBackground(Theme.BG);
        right.add(buildTopBar(), BorderLayout.NORTH);
        right.add(stage, BorderLayout.CENTER);
        root.add(right, BorderLayout.CENTER);
        setContentPane(root);

        parking.addListener(() -> pages.get(current).refresh());
        goTo(pages.containsKey(startPage) ? startPage : "dashboard");
        Timer t = new Timer(1000, e -> {
            clockText = LocalDateTime.now().format(DateTimeFormatter.ofPattern("EEE, dd MMM yyyy  •  hh:mm:ss a", Locale.ENGLISH));
            root.repaint(0, 0, getWidth(), 70);
        });
        t.setInitialDelay(0);
        t.start();
    }

    private void addPage(String key, String label, String icon, BasePanel panel) {
        pages.put(key, panel);
        stage.add(panel, key);
        nav.put(key, new NavItem(label, icon, key));
    }

    // -------------------------------------------------------------- sidebar
    private JPanel buildSidebar() {
        JPanel s = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(Theme.SIDEBAR);
                g.fillRect(0, 0, getWidth(), getHeight());
                g.setColor(Theme.BORDER);
                g.fillRect(getWidth() - 1, 0, 1, getHeight());
            }
        };
        s.setLayout(new BoxLayout(s, BoxLayout.Y_AXIS));
        s.setPreferredSize(new Dimension(244, 0));
        s.setBorder(new EmptyBorder(16, 14, 14, 14));

        JComponent brand = new JComponent() {
            { setPreferredSize(new Dimension(216, 48)); setMaximumSize(new Dimension(Integer.MAX_VALUE, 48)); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = Ui.aa(g);
                g2.setColor(Theme.PRIMARY);
                g2.fillRoundRect(2, 6, 36, 36, 10, 10);
                g2.setColor(Theme.PRIMARY_FG);
                g2.setFont(Theme.font(Font.BOLD, 21));
                g2.drawString("P", 14, 32);
                g2.setColor(Theme.ACCENT);
                g2.fillOval(30, 8, 8, 8);
                g2.setColor(Theme.TEXT);
                g2.setFont(Theme.font(Font.BOLD, 16));
                g2.drawString("ParkEase", 48, 22);
                g2.setColor(Theme.MUTED);
                g2.setFont(Theme.font(Font.PLAIN, 12));
                g2.drawString("Slot management", 48, 38);
                g2.dispose();
            }
        };
        brand.setAlignmentX(0f);
        s.add(brand);
        s.add(Box.createVerticalStrut(14));

        String[][] groups = {{"OVERVIEW", "dashboard"}, {"OPERATIONS", "slots", "entry", "exit"},
                {"INSIGHTS", "history", "reports"}, {"ADMIN", "admin"}};
        for (String[] grp : groups) {
            boolean any = false;
            for (int i = 1; i < grp.length; i++) any |= nav.containsKey(grp[i]);
            if (!any) continue;
            s.add(section(grp[0]));
            for (int i = 1; i < grp.length; i++) {
                NavItem n = nav.get(grp[i]);
                if (n == null) continue;
                n.setAlignmentX(0f);
                s.add(n);
                s.add(Box.createVerticalStrut(2));
            }
        }
        s.add(Box.createVerticalGlue());

        JComponent me = new JComponent() {
            { setPreferredSize(new Dimension(216, 56)); setMaximumSize(new Dimension(Integer.MAX_VALUE, 56)); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = Ui.aa(g);
                g2.setColor(Theme.FIELD);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                g2.setColor(Theme.BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                g2.setColor(Theme.ACCENT);
                g2.fillOval(10, 11, 34, 34);
                g2.setColor(Color.WHITE);
                g2.setFont(Theme.font(Font.BOLD, 15));
                String ini = user.getFullName().substring(0, 1).toUpperCase();
                g2.drawString(ini, 27 - g2.getFontMetrics().stringWidth(ini) / 2, 34);
                g2.setColor(Theme.TEXT);
                g2.setFont(Theme.font(Font.BOLD, 13));
                String name = user.getFullName();
                if (name.length() > 16) name = name.substring(0, 15) + "…";
                g2.drawString(name, 54, 27);
                g2.setColor(Theme.MUTED);
                g2.setFont(Theme.font(Font.PLAIN, 12));
                g2.drawString(user.getRole().getLabel(), 54, 43);
                g2.dispose();
            }
        };
        me.setAlignmentX(0f);
        s.add(me);
        s.add(Box.createVerticalStrut(8));
        NavItem mode = new NavItem(Theme.isDark() ? "Light mode" : "Dark mode", Theme.isDark() ? "sun" : "moon", "@theme");
        mode.setAlignmentX(0f);
        s.add(mode);
        s.add(Box.createVerticalStrut(2));
        NavItem out = new NavItem("Sign out", "logout", "@logout");
        out.setAlignmentX(0f);
        s.add(out);
        return s;
    }

    private JComponent section(String text) {
        JComponent c = new JComponent() {
            { setPreferredSize(new Dimension(216, 30)); setMaximumSize(new Dimension(Integer.MAX_VALUE, 30)); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = Ui.aa(g);
                g2.setColor(Theme.MUTED);
                g2.setFont(Theme.font(Font.BOLD, 10));
                g2.drawString(text, 10, 22);
                g2.dispose();
            }
        };
        c.setAlignmentX(0f);
        return c;
    }

    // --------------------------------------------------------------- top bar
    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = Ui.aa(g);
                g2.setColor(Theme.SURFACE);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(Theme.BORDER);
                g2.fillRect(0, getHeight() - 1, getWidth(), 1);
                int hr = LocalDateTime.now().getHour();
                String greet = (hr < 12 ? "Good morning, " : hr < 17 ? "Good afternoon, " : "Good evening, ") + user.getFullName().split(" ")[0];
                // breadcrumb
                g2.setFont(Theme.font(Font.PLAIN, 13));
                g2.setColor(Theme.MUTED);
                String root = "ParkEase  /  ";
                g2.drawString(root, 28, 33);
                g2.setColor(Theme.TEXT);
                g2.setFont(Theme.font(Font.BOLD, 13));
                g2.drawString(nav.get(current).label, 28 + g2.getFontMetrics(Theme.font(Font.PLAIN, 13)).stringWidth(root), 33);
                // right: clock chip + greeting
                g2.setFont(Theme.font(Font.PLAIN, 12));
                int cw = g2.getFontMetrics().stringWidth(clockText) + 28;
                int cx = getWidth() - cw - 24;
                g2.setColor(Theme.FIELD);
                g2.fillRoundRect(cx, 14, cw, 30, 30, 30);
                g2.setColor(Theme.BORDER);
                g2.drawRoundRect(cx, 14, cw, 30, 30, 30);
                g2.setColor(Theme.SUCCESS);
                g2.fillOval(cx + 11, 26, 7, 7);
                g2.setColor(Theme.MUTED);
                g2.drawString(clockText, cx + 24, 33);
                g2.setFont(Theme.font(Font.PLAIN, 13));
                int gw = g2.getFontMetrics().stringWidth(greet);
                g2.drawString(greet, cx - gw - 18, 33);
                g2.dispose();
            }
        };
        bar.setPreferredSize(new Dimension(0, 58));
        return bar;
    }

    // ------------------------------------------------------------ AppContext
    @Override public ParkingService parking() { return parking; }
    @Override public AuthService auth() { return auth; }
    @Override public ReportService reports() { return reports; }
    @Override public User user() { return user; }
    @Override public Window window() { return this; }

    @Override
    public void goTo(String page) {
        if (!pages.containsKey(page)) return;
        current = page;
        cards.show(stage, page);
        nav.forEach((k, v) -> v.setActive(k.equals(page)));
        pages.get(page).onShow();
        repaint();
    }

    @Override
    public void goEntry(String slotId) {
        ((EntryPanel) pages.get("entry")).prefill(slotId);
        goTo("entry");
    }

    @Override
    public void goExit(String ticketId) {
        ((ExitPanel) pages.get("exit")).select(ticketId);
        goTo("exit");
    }

    @Override
    public void toast(String message, Toast.Kind kind) { Toast.show(this, message, kind); }

    private void toggleTheme() {
        parking.getSettings().setDarkMode(!Theme.isDark());
        try {
            parking.getSettings().save();
        } catch (IOException ex) {
            System.err.println("Could not save theme: " + ex.getMessage());
        }
        Theme.apply(!Theme.isDark());
        dispose();
        onThemeChange.accept(current);
    }

    // ------------------------------------------------------------- nav item
    private final class NavItem extends JComponent {
        final String label;
        private final String iconKey;
        private boolean active, hover;

        NavItem(String label, String iconKey, String key) {
            this.label = label;
            this.iconKey = iconKey;
            setPreferredSize(new Dimension(216, 40));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
                @Override public void mouseClicked(MouseEvent e) {
                    switch (key) {
                        case "@logout" -> { dispose(); auth.logout(); onLogout.run(); }
                        case "@theme" -> toggleTheme();
                        default -> goTo(key);
                    }
                }
            });
        }

        void setActive(boolean a) { active = a; repaint(); }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Ui.aa(g);
            int w = getWidth(), h = getHeight();
            if (active) {
                g2.setColor(Theme.PRIMARY_SOFT);
                g2.fillRoundRect(0, 0, w, h, 10, 10);
                g2.setColor(Theme.ACCENT);
                g2.fillRoundRect(0, 10, 3, h - 20, 3, 3);
            } else if (hover) {
                g2.setColor(Theme.SIDEBAR_HOVER);
                g2.fillRoundRect(0, 0, w, h, 10, 10);
            }
            Color c = active ? Theme.TEXT : Theme.MUTED;
            Icons.nav(iconKey, 18, active ? Theme.ACCENT : c).paintIcon(this, g2, 14, (h - 18) / 2);
            g2.setColor(c);
            g2.setFont(Theme.font(active ? Font.BOLD : Font.PLAIN, 14));
            g2.drawString(label, 44, h / 2 + 5);
            g2.dispose();
        }
    }
}
