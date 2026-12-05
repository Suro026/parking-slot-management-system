package com.parking.ui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.TableCellRenderer;

/** Draws a table cell value as a coloured pill. */
public class ChipRenderer extends JPanel implements TableCellRenderer {

    private String text = "";
    private Color fg = Theme.TEXT, bg = Theme.FIELD;
    private boolean selected;
    private int row;

    public ChipRenderer() { setOpaque(false); }

    @Override
    public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
        text = v == null ? "" : v.toString();
        selected = sel;
        row = r;
        switch (text) {
            case "Active", "Available", "ADMIN", "Administrator" -> { fg = Theme.ACCENT; bg = Ui.alpha(Theme.ACCENT, 32); }
            case "Completed", "Paid" -> { fg = Theme.SUCCESS; bg = Ui.alpha(Theme.SUCCESS, 32); }
            case "Attendant" -> { fg = Theme.INFO; bg = Ui.alpha(Theme.INFO, 32); }
            default -> { fg = Theme.MUTED; bg = Theme.PRIMARY_SOFT; }
        }
        return this;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Ui.aa(g);
        g2.setColor(selected ? Theme.PRIMARY_SOFT : Theme.SURFACE);
        g2.fillRect(0, 0, getWidth(), getHeight());
        g2.setFont(Theme.font(Font.BOLD, 11));
        int tw = g2.getFontMetrics().stringWidth(text);
        int w = tw + 22, h = 24, x = 14, y = (getHeight() - h) / 2;
        g2.setColor(bg);
        g2.fillRoundRect(x, y, w, h, h, h);
        g2.setColor(fg);
        g2.drawString(text, x + 11, y + 16);
        g2.setColor(Theme.BORDER);
        g2.fillRect(0, getHeight() - 1, getWidth(), 1);
        g2.dispose();
    }
}
