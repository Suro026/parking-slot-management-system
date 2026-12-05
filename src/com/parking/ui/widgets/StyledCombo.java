package com.parking.ui.widgets;

import com.parking.ui.Theme;
import com.parking.ui.Ui;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.ComboPopup;

/** Drop-down that matches {@link StyledField}. */
public class StyledCombo<T> extends JComboBox<T> {

    public StyledCombo() {
        setOpaque(false);
        setFont(Theme.font(Font.PLAIN, 14));
        setForeground(Theme.TEXT);
        setBorder(new EmptyBorder(0, 8, 0, 0));
        setPreferredSize(new Dimension(200, 44));
        setFocusable(true);
        setUI(new BasicComboBoxUI() {
            @Override protected JButton createArrowButton() {
                JButton b = new JButton() {
                    @Override protected void paintComponent(Graphics g) {
                        Graphics2D g2 = Ui.aa(g);
                        g2.setColor(Theme.MUTED);
                        g2.setStroke(new java.awt.BasicStroke(2f, java.awt.BasicStroke.CAP_ROUND, java.awt.BasicStroke.JOIN_ROUND));
                        int cx = getWidth() / 2, cy = getHeight() / 2;
                        g2.drawLine(cx - 4, cy - 2, cx, cy + 2);
                        g2.drawLine(cx, cy + 2, cx + 4, cy - 2);
                        g2.dispose();
                    }
                };
                b.setBorder(BorderFactory.createEmptyBorder());
                b.setContentAreaFilled(false);
                b.setFocusable(false);
                b.setPreferredSize(new Dimension(34, 40));
                return b;
            }
            @Override public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) { }
            @Override protected ComboPopup createPopup() {
                BasicComboPopup p = new BasicComboPopup(comboBox);
                p.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
                return p;
            }
        });
        setRenderer(new javax.swing.DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object v, int idx, boolean sel, boolean foc) {
                JLabel l = (JLabel) super.getListCellRendererComponent(list, v, idx, sel, false);
                l.setFont(Theme.font(Font.PLAIN, 14));
                l.setForeground(Theme.TEXT);
                l.setBorder(new EmptyBorder(8, 12, 8, 12));
                l.setOpaque(idx >= 0);
                l.setBackground(sel ? Theme.PRIMARY_SOFT : Theme.SURFACE);
                return l;
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        StyledField.paintBack(this, g, hasFocus() || isPopupVisible(), false);
        super.paintComponent(g);
    }
}
