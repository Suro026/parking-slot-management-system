package com.parking.ui.widgets;

import com.parking.ui.Theme;
import com.parking.ui.Ui;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import javax.swing.JComponent;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

/** Rounded text input with focus ring and placeholder text. */
public class StyledField extends JTextField {

    private String placeholder = "";
    private boolean error;

    public StyledField(String placeholder) {
        this.placeholder = placeholder;
        StyledField.setup(this);
    }

    public StyledField placeholder(String p) { placeholder = p; repaint(); return this; }

    public void setError(boolean e) { error = e; repaint(); }

    static void setup(JTextField f) {
        f.setOpaque(false);
        f.setFont(Theme.font(Font.PLAIN, 14));
        f.setForeground(Theme.TEXT);
        f.setCaretColor(Theme.PRIMARY);
        f.setSelectionColor(Ui.alpha(Theme.PRIMARY, 70));
        f.setBorder(new EmptyBorder(10, 14, 10, 14));
        f.setPreferredSize(new Dimension(200, 44));
        f.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { f.repaint(); }
            @Override public void focusLost(FocusEvent e) { f.repaint(); }
        });
    }

    static void paintBack(JComponent c, Graphics g, boolean focus, boolean error) {
        Graphics2D g2 = Ui.aa(g);
        int w = c.getWidth(), h = c.getHeight();
        g2.setColor(c.isEnabled() ? Theme.FIELD : new Color(0xEEF1F5));
        g2.fillRoundRect(0, 0, w - 1, h - 1, 14, 14);
        if (focus) {
            g2.setColor(Ui.alpha(error ? Theme.DANGER : Theme.PRIMARY, 45));
            g2.fillRoundRect(0, 0, w, h, 16, 16);
            g2.setColor(Theme.SURFACE);
            g2.fillRoundRect(1, 1, w - 3, h - 3, 13, 13);
        }
        g2.setColor(error ? Theme.DANGER : focus ? Theme.PRIMARY : Theme.BORDER);
        g2.drawRoundRect(0, 0, w - 1, h - 1, 14, 14);
        g2.dispose();
    }

    @Override
    protected void paintComponent(Graphics g) {
        paintBack(this, g, hasFocus(), error);
        super.paintComponent(g);
        if (getText().isEmpty() && !placeholder.isEmpty()) {
            Graphics2D g2 = Ui.aa(g);
            g2.setColor(new Color(0x94A3B8));
            g2.setFont(getFont());
            g2.drawString(placeholder, getInsets().left, (getHeight() + g2.getFontMetrics().getAscent() - g2.getFontMetrics().getDescent()) / 2);
            g2.dispose();
        }
    }

    /** Password variant sharing the same look. */
    public static class Password extends JPasswordField {
        public Password() {
            setOpaque(false);
            setFont(Theme.font(Font.PLAIN, 14));
            setForeground(Theme.TEXT);
            setCaretColor(Theme.PRIMARY);
            setBorder(new EmptyBorder(10, 14, 10, 14));
            setPreferredSize(new Dimension(200, 44));
            setEchoChar('•');
            addFocusListener(new FocusAdapter() {
                @Override public void focusGained(FocusEvent e) { repaint(); }
                @Override public void focusLost(FocusEvent e) { repaint(); }
            });
        }
        @Override protected void paintComponent(Graphics g) {
            paintBack(this, g, hasFocus(), false);
            super.paintComponent(g);
            if (getPassword().length == 0) {
                Graphics2D g2 = Ui.aa(g);
                g2.setColor(new Color(0x94A3B8));
                g2.setFont(getFont());
                g2.drawString("Password", getInsets().left, (getHeight() + g2.getFontMetrics().getAscent() - g2.getFontMetrics().getDescent()) / 2);
                g2.dispose();
            }
        }
    }
}
