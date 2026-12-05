package com.parking.ui;

import com.parking.model.User;
import com.parking.service.AuthService;
import com.parking.service.ParkingService;
import com.parking.service.ReportService;
import com.parking.ui.widgets.Toast;
import java.awt.Window;

/** What every page needs from the main window (dependency hand-off + navigation). */
public interface AppContext {
    ParkingService parking();
    AuthService auth();
    ReportService reports();
    User user();
    Window window();
    void goTo(String page);
    void goEntry(String slotId);
    void goExit(String ticketId);
    void toast(String message, Toast.Kind kind);
}
