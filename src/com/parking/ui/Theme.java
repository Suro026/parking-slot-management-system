package com.parking.ui;

import com.parking.model.SlotStatus;
import com.parking.model.VehicleType;
import java.awt.Color;
import java.awt.Font;

/**
 * Central design tokens (neutral "zinc" palette, light and dark).
 * Colours are plain static fields so the whole UI can be rebuilt after {@link #apply(boolean)}.
 */
public final class Theme {

    public static Color BG, SURFACE, SIDEBAR, BORDER, TEXT, MUTED, FIELD;
    public static Color PRIMARY, PRIMARY_FG, PRIMARY_DARK, PRIMARY_SOFT, ACCENT;
    public static Color SUCCESS, SUCCESS_SOFT, DANGER, DANGER_SOFT, WARN, WARN_SOFT, INFO;
    public static Color SIDEBAR_HOVER;
    private static boolean dark;

    static { apply(false); }

    private Theme() { }

    public static boolean isDark() { return dark; }

    public static void apply(boolean useDark) {
        dark = useDark;
        if (!useDark) {
            BG = new Color(0xF4F4F5);
            SURFACE = Color.WHITE;
            SIDEBAR = Color.WHITE;
            SIDEBAR_HOVER = new Color(0xF4F4F5);
            BORDER = new Color(0xE4E4E7);
            TEXT = new Color(0x18181B);
            MUTED = new Color(0x71717A);
            FIELD = new Color(0xFAFAFA);
            PRIMARY = new Color(0x18181B);
            PRIMARY_FG = new Color(0xFAFAFA);
            PRIMARY_DARK = new Color(0x3F3F46);
            PRIMARY_SOFT = new Color(0xF4F4F5);
            ACCENT = new Color(0x6366F1);
            SUCCESS = new Color(0x10B981);
            SUCCESS_SOFT = new Color(0xE8FAF3);
            DANGER = new Color(0xEF4444);
            DANGER_SOFT = new Color(0xFEF0F0);
            WARN = new Color(0xF59E0B);
            WARN_SOFT = new Color(0xFEF6E4);
            INFO = new Color(0x0EA5E9);
        } else {
            BG = new Color(0x09090B);
            SURFACE = new Color(0x131316);
            SIDEBAR = new Color(0x0C0C0F);
            SIDEBAR_HOVER = new Color(0x1C1C21);
            BORDER = new Color(0x27272A);
            TEXT = new Color(0xFAFAFA);
            MUTED = new Color(0xA1A1AA);
            FIELD = new Color(0x1B1B1F);
            PRIMARY = new Color(0xFAFAFA);
            PRIMARY_FG = new Color(0x18181B);
            PRIMARY_DARK = new Color(0xD4D4D8);
            PRIMARY_SOFT = new Color(0x232327);
            ACCENT = new Color(0x818CF8);
            SUCCESS = new Color(0x34D399);
            SUCCESS_SOFT = new Color(0x10261F);
            DANGER = new Color(0xF87171);
            DANGER_SOFT = new Color(0x2C1517);
            WARN = new Color(0xFBBF24);
            WARN_SOFT = new Color(0x2A2210);
            INFO = new Color(0x38BDF8);
        }
    }

    public static Font font(int style, float size) {
        return new Font("Segoe UI", style, 12).deriveFont(style, size);
    }

    public static Color statusColor(SlotStatus s) {
        return switch (s) {
            case AVAILABLE -> SUCCESS;
            case OCCUPIED -> DANGER;
            case RESERVED -> WARN;
            case MAINTENANCE -> new Color(0x94A3B8);
        };
    }

    public static Color statusSoft(SlotStatus s) {
        return switch (s) {
            case AVAILABLE -> SUCCESS_SOFT;
            case OCCUPIED -> DANGER_SOFT;
            case RESERVED -> WARN_SOFT;
            case MAINTENANCE -> PRIMARY_SOFT;
        };
    }

    public static Color typeColor(VehicleType t) {
        return switch (t) {
            case CAR -> ACCENT;
            case BIKE -> INFO;
            case TRUCK -> WARN;
            case EV -> SUCCESS;
        };
    }
}
