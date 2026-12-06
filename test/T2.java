import com.parking.service.*;
import com.parking.ui.*;
import com.parking.model.*;
import java.awt.*;
import java.nio.file.*;
import javax.swing.*;
import java.util.*;
import java.util.List;

public class T2 {
    static void all(Component c, List<Component> out) {
        out.add(c);
        if (c instanceof Container k) for (Component x : k.getComponents()) all(x, out);
    }
    public static void main(String[] a) throws Exception {
        Path dir = Files.createTempDirectory("t2");
        UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        Settings s = new Settings(dir); AuthService auth = new AuthService(dir);
        ParkingService ps = new ParkingService(dir, s); ReportService rs = new ReportService(ps);
        // TC26
        boolean[] logged = {false};
        LoginFrame[] lf = new LoginFrame[1];
        SwingUtilities.invokeAndWait(() -> { lf[0] = new LoginFrame(auth, u -> logged[0] = true); lf[0].setVisible(true); });
        Thread.sleep(500);
        List<Component> comps = new ArrayList<>();
        SwingUtilities.invokeAndWait(() -> all(lf[0].getContentPane(), comps));
        javax.swing.text.JTextComponent user = null, pass = null; AbstractButton go = null; List<JLabel> labels = new ArrayList<>();
        for (Component c : comps) {
            if (c instanceof JPasswordField p) pass = p;
            else if (c instanceof javax.swing.text.JTextComponent t && user == null) user = t;
            if (c instanceof AbstractButton b && "Sign in".equals(b.getText())) go = b;
            if (c instanceof JLabel l) labels.add(l);
        }
        System.out.println("TC26 found user=" + (user != null) + " pass=" + (pass != null) + " go=" + (go != null));
        final var uu = user; final var pp = pass; final var gg = go;
        SwingUtilities.invokeAndWait(() -> { uu.setText("admin"); pp.setText("wrongpass"); gg.doClick(); });
        Thread.sleep(400);
        for (JLabel l : labels) if (l.getForeground() != null && l.getText() != null && !l.getText().isBlank() && l.getText().toLowerCase().contains("invalid") || l.getText().toLowerCase().contains("incorrect") || l.getText().toLowerCase().contains("wrong"))
            System.out.println("TC26 error label: \"" + l.getText() + "\"  loggedIn=" + logged[0] + "  passFieldCleared=" + (pp.getText().isEmpty()));
        SwingUtilities.invokeAndWait(() -> lf[0].dispose());
        // TC27
        User u = auth.login("admin", "admin123");
        MainFrame[] f = new MainFrame[1];
        SwingUtilities.invokeAndWait(() -> { f[0] = new MainFrame(ps, auth, rs, u, "history", () -> {}, p -> {}); f[0].setVisible(true); });
        Thread.sleep(1200);
        List<Component> hc = new ArrayList<>();
        SwingUtilities.invokeAndWait(() -> all(f[0].getContentPane(), hc));
        AbstractButton ex = null; JTable table = null;
        for (Component c : hc) { if (c instanceof AbstractButton b && "Export CSV".equals(b.getText())) ex = b; if (c instanceof JTable t) table = t; }
        System.out.println("TC27 export button found=" + (ex != null) + " rows=" + (table == null ? -1 : table.getRowCount()));
        Path out = dir.resolve("export.csv");
        Thread watcher = new Thread(() -> {
            try {
                for (int i = 0; i < 40; i++) {
                    Thread.sleep(250);
                    List<Component> wc = new ArrayList<>();
                    for (Window w : Window.getWindows()) if (w.isShowing()) all(w, wc);
                    for (Component c : wc) if (c instanceof JFileChooser fc) {
                        SwingUtilities.invokeAndWait(() -> { fc.setSelectedFile(out.toFile()); fc.approveSelection(); });
                        return;
                    }
                }
            } catch (Exception e) { e.printStackTrace(); }
        });
        watcher.start();
        final var ee = ex;
        SwingUtilities.invokeLater(() -> ee.doClick());
        watcher.join(12000);
        Thread.sleep(800);
        if (Files.exists(out)) {
            List<String> lines = Files.readAllLines(out);
            System.out.println("TC27 file written, lines=" + lines.size() + " (header + " + (lines.size() - 1) + " rows)");
            System.out.println("TC27 header: " + lines.get(0));
            System.out.println("TC27 row1: " + lines.get(1));
        } else System.out.println("TC27 FILE NOT WRITTEN");
        System.exit(0);
    }
}
