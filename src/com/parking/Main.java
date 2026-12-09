package com.parking;

import com.parking.service.AuthService;
import com.parking.service.ParkingService;
import com.parking.service.ReportService;
import com.parking.ui.LoginFrame;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/*
 * Main - PROGRAM YAHIN SE SHURU HOTA hai (main method).
 * Kaam: (1) data folder aur services banana (2) Login window kholna.
 * Flow:  Main -> LoginFrame -> (login sahi hone par) MainFrame -> alag-alag panels
 */
public class Main {

    public static void main(String[] args) {
        // Swing ka saara kaam "Event Dispatch Thread" par hona chahiye, isliye invokeLater use karte hain
        SwingUtilities.invokeLater(() -> {
            try {
                // Windows jaisa dikhne wala look (default Java look se behtar lagta hai)
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                // look nahi laga to koi baat nahi, default chalega
            }

            try {
                Path dataFolder = Paths.get("data");               // saari CSV files yahin banengi
                ParkingService parking = new ParkingService(dataFolder);
                AuthService auth = new AuthService(dataFolder);
                ReportService report = new ReportService(parking);

                new LoginFrame(parking, auth, report).setVisible(true);   // login window dikhao
            } catch (IOException e) {
                JOptionPane.showMessageDialog(null, "Could not read data files: " + e.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
