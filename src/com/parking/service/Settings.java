package com.parking.service;

import com.parking.model.VehicleType;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.Map;
import java.util.Properties;

/** Tariff and policy settings, persisted as a .properties file. */
public class Settings {

    private final Path file;
    private final Map<VehicleType, Double> rates = new EnumMap<>(VehicleType.class);
    private int graceMinutes = 10;
    private int dailyCapHours = 10;
    private int weekendSurchargePercent = 20;
    private boolean darkMode;

    public Settings(Path dir) {
        this.file = dir.resolve("settings.properties");
        for (VehicleType t : VehicleType.values()) rates.put(t, t.getDefaultRate());
        load();
    }

    private void load() {
        if (!Files.exists(file)) return;
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(file)) {
            p.load(in);
            for (VehicleType t : VehicleType.values()) {
                rates.put(t, Double.parseDouble(p.getProperty("rate." + t.name(), String.valueOf(t.getDefaultRate()))));
            }
            graceMinutes = Integer.parseInt(p.getProperty("graceMinutes", "10"));
            dailyCapHours = Integer.parseInt(p.getProperty("dailyCapHours", "10"));
            weekendSurchargePercent = Integer.parseInt(p.getProperty("weekendSurchargePercent", "20"));
            darkMode = Boolean.parseBoolean(p.getProperty("darkMode", "false"));
        } catch (IOException | NumberFormatException e) {
            System.err.println("Could not read settings, using defaults: " + e.getMessage());
        }
    }

    public void save() throws IOException {
        Files.createDirectories(file.getParent());
        Properties p = new Properties();
        rates.forEach((t, v) -> p.setProperty("rate." + t.name(), String.valueOf(v)));
        p.setProperty("graceMinutes", String.valueOf(graceMinutes));
        p.setProperty("dailyCapHours", String.valueOf(dailyCapHours));
        p.setProperty("weekendSurchargePercent", String.valueOf(weekendSurchargePercent));
        p.setProperty("darkMode", String.valueOf(darkMode));
        try (OutputStream out = Files.newOutputStream(file)) {
            p.store(out, "Parking tariff settings");
        }
    }

    public double getRate(VehicleType t) { return rates.get(t); }
    public void setRate(VehicleType t, double rate) { rates.put(t, rate); }
    public boolean isDarkMode() { return darkMode; }
    public void setDarkMode(boolean v) { darkMode = v; }
    public int getGraceMinutes() { return graceMinutes; }
    public void setGraceMinutes(int v) { graceMinutes = v; }
    public int getDailyCapHours() { return dailyCapHours; }
    public void setDailyCapHours(int v) { dailyCapHours = v; }
    public int getWeekendSurchargePercent() { return weekendSurchargePercent; }
    public void setWeekendSurchargePercent(int v) { weekendSurchargePercent = v; }
}
