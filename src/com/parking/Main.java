package com.parking;

import com.parking.model.User;
import com.parking.service.AuthService;
import com.parking.service.ParkingService;
import com.parking.service.ReportService;
import com.parking.service.Settings;
import com.parking.ui.LoginFrame;
import com.parking.ui.MainFrame;
import com.parking.ui.Theme;
import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** Entry point: wires the services together and shows the login screen. */
public final class Main {

    private Main() { }

    public static void main(String[] args) {
        System.setProperty("sun.java2d.uiScale.enabled", "true");
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignored) { /* fall back to default look */ }
            UIManager.put("ToolTip.font", Theme.font(0, 12));
            showLogin(dataDir());
        });
    }

    /** The "data" folder sits next to the jar (or next to the classes folder when run from an IDE). */
    static Path dataDir() {
        try {
            File loc = new File(Main.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            return loc.getParentFile().toPath().resolve("data");
        } catch (Exception e) {
            return Paths.get(System.getProperty("user.dir"), "data");
        }
    }

    private static void showLogin(Path dir) {
        Settings settings = new Settings(dir);
        AuthService auth = new AuthService(dir);
        ParkingService parking = new ParkingService(dir, settings);
        ReportService reports = new ReportService(parking);
        Theme.apply(false); // the sign-in screen is always light
        new LoginFrame(auth, user -> {
            Theme.apply(settings.isDarkMode());
            openMain(dir, parking, auth, reports, user, "dashboard");
        }).setVisible(true);
    }

    private static void openMain(Path dir, ParkingService parking, AuthService auth, ReportService reports,
                                 User user, String page) {
        new MainFrame(parking, auth, reports, user, page, () -> showLogin(dir),
                next -> SwingUtilities.invokeLater(() -> openMain(dir, parking, auth, reports, user, next)))
                .setVisible(true);
    }
}
