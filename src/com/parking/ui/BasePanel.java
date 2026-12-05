package com.parking.ui;

import com.parking.ui.widgets.RoundedPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.LayoutManager;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

/** Base class of all pages: themed background, shared helpers, refresh hook. */
public abstract class BasePanel extends JPanel {

    protected final AppContext ctx;

    protected BasePanel(AppContext ctx) {
        super(new BorderLayout());
        this.ctx = ctx;
        setBackground(Theme.BG);
        setBorder(new EmptyBorder(20, 28, 20, 28));
    }

    /** Re-read data from the services and repaint. */
    public abstract void refresh();

    /** Called each time the page becomes visible. */
    public void onShow() { refresh(); }

    protected static RoundedPanel card(String title, String subtitle, JComponent body) {
        RoundedPanel p = new RoundedPanel(new BorderLayout(0, 12), 20);
        JPanel head = Ui.clear(new BorderLayout());
        head.add(Ui.label(title, 16, Font.BOLD, Theme.TEXT), BorderLayout.NORTH);
        if (subtitle != null && !subtitle.isEmpty()) head.add(Ui.label(subtitle, 12, Font.PLAIN, Theme.MUTED), BorderLayout.SOUTH);
        p.add(head, BorderLayout.NORTH);
        p.add(body, BorderLayout.CENTER);
        return p;
    }

    protected static JPanel pageHeader(String title, String subtitle, Component right) {
        JPanel h = Ui.clear(new BorderLayout());
        h.setBorder(new EmptyBorder(0, 2, 18, 2));
        JPanel left = Ui.clear(new BorderLayout());
        left.add(Ui.label(title, 24, Font.BOLD, Theme.TEXT), BorderLayout.NORTH);
        left.add(Ui.label(subtitle, 13, Font.PLAIN, Theme.MUTED), BorderLayout.SOUTH);
        h.add(left, BorderLayout.CENTER);
        if (right != null) h.add(right, BorderLayout.EAST);
        return h;
    }

    protected static JLabel fieldLabel(String text) {
        JLabel l = Ui.label(text, 12, Font.BOLD, Theme.MUTED);
        l.setBorder(new EmptyBorder(0, 2, 6, 0));
        return l;
    }

    protected static Color dim(Color c) { return Ui.alpha(c, 40); }
}
