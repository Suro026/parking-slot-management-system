package com.parking.ui;

import javax.swing.JPanel;
import javax.swing.table.DefaultTableModel;

/*
 * BasePanel - saare page-panels (Dashboard, Slots, CheckIn...) ki common parent (ABSTRACT class).
 * refresh() har panel ko likhna hi padega: jab user tab badle ya koi kaam ho jaye,
 * panel apna data dobara screen par bhar leta hai.
 */
public abstract class BasePanel extends JPanel {

    // Panel ka data dobara load karke screen update karo (har child apne tareeke se likhega)
    public abstract void refresh();

    // Table ke liye aisa model jisme user cell ko type karke badal na sake (sirf dekh sake)
    protected static DefaultTableModel newModel(String... columns) {
        return new DefaultTableModel(columns, 0) {          // anonymous class: DefaultTableModel ka chhota version
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;                               // koi bhi cell edit nahi hoga
            }
        };
    }
}
