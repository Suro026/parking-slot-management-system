package com.parking.ui;

import com.parking.ui.widgets.FancyButton;
import com.parking.ui.widgets.RoundedPanel;
import com.parking.ui.widgets.StyledField;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Window;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.border.EmptyBorder;

/** Modern replacements for JOptionPane. */
public final class Dialogs {

    private Dialogs() { }

    /** Builds an undecorated, shadowed modal dialog around the given body. */
    public static JDialog modal(Window owner, JComponent body) {
        JDialog d = new JDialog(owner, java.awt.Dialog.ModalityType.APPLICATION_MODAL);
        d.setUndecorated(true);
        d.setBackground(new Color(0, 0, 0, 0));
        RoundedPanel shell = new RoundedPanel(new BorderLayout(), 6, 18).withShadow();
        shell.add(body, BorderLayout.CENTER);
        JPanel root = Ui.clear(new BorderLayout());
        root.add(shell, BorderLayout.CENTER);
        d.setContentPane(root);
        d.getRootPane().registerKeyboardAction(e -> d.dispose(),
                javax.swing.KeyStroke.getKeyStroke("ESCAPE"), JComponent.WHEN_IN_FOCUSED_WINDOW);
        return d;
    }

    public static void show(JDialog d, Window owner) {
        d.pack();
        d.setLocationRelativeTo(owner);
        d.setVisible(true);
    }

    private static JPanel messageBody(String title, String msg, Color accent, FancyButton... buttons) {
        JPanel body = Ui.clear(new BorderLayout(0, 14));
        body.setBorder(new EmptyBorder(14, 16, 12, 16));
        JPanel top = Ui.clear(new BorderLayout(0, 8));
        JPanel bar = new JPanel();
        bar.setBackground(accent);
        bar.setPreferredSize(new Dimension(44, 4));
        JPanel barWrap = Ui.clear(new FlowLayout(FlowLayout.LEFT, 0, 0));
        barWrap.add(bar);
        top.add(barWrap, BorderLayout.NORTH);
        top.add(Ui.label(title, 18, Font.BOLD, Theme.TEXT), BorderLayout.CENTER);
        body.add(top, BorderLayout.NORTH);
        JTextArea t = new JTextArea(msg);
        t.setEditable(false);
        t.setOpaque(false);
        t.setLineWrap(true);
        t.setWrapStyleWord(true);
        t.setFont(Theme.font(Font.PLAIN, 14));
        t.setForeground(Theme.MUTED);
        t.setPreferredSize(new Dimension(340, Math.max(40, 20 * (msg.length() / 42 + 1))));
        body.add(t, BorderLayout.CENTER);
        JPanel btns = Ui.clear(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        for (FancyButton b : buttons) btns.add(b);
        body.add(btns, BorderLayout.SOUTH);
        return body;
    }

    public static void info(Window owner, String title, String msg, boolean error) {
        FancyButton ok = new FancyButton("Got it", error ? FancyButton.Kind.DANGER : FancyButton.Kind.PRIMARY);
        JDialog d = modal(owner, messageBody(title, msg, error ? Theme.DANGER : Theme.PRIMARY, ok));
        ok.addActionListener(e -> d.dispose());
        d.getRootPane().setDefaultButton(ok);
        show(d, owner);
    }

    public static boolean confirm(Window owner, String title, String msg, String okText, boolean danger) {
        boolean[] result = {false};
        FancyButton cancel = new FancyButton("Cancel", FancyButton.Kind.GHOST);
        FancyButton ok = new FancyButton(okText, danger ? FancyButton.Kind.DANGER : FancyButton.Kind.PRIMARY);
        JDialog d = modal(owner, messageBody(title, msg, danger ? Theme.DANGER : Theme.PRIMARY, cancel, ok));
        cancel.addActionListener(e -> d.dispose());
        ok.addActionListener(e -> { result[0] = true; d.dispose(); });
        show(d, owner);
        return result[0];
    }

    /** Returns the entered text, or null when cancelled. */
    public static String prompt(Window owner, String title, String msg, String placeholder, String okText) {
        String[] result = {null};
        StyledField field = new StyledField(placeholder);
        FancyButton cancel = new FancyButton("Cancel", FancyButton.Kind.GHOST);
        FancyButton ok = new FancyButton(okText, FancyButton.Kind.PRIMARY);
        JPanel body = messageBody(title, msg, Theme.PRIMARY, cancel, ok);
        JPanel center = Ui.clear(new BorderLayout(0, 10));
        center.add(body.getComponent(1), BorderLayout.NORTH);
        center.add(field, BorderLayout.CENTER);
        body.add(center, BorderLayout.CENTER);
        JDialog d = modal(owner, body);
        cancel.addActionListener(e -> d.dispose());
        ok.addActionListener(e -> { result[0] = field.getText(); d.dispose(); });
        d.getRootPane().setDefaultButton(ok);
        d.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override public void windowOpened(java.awt.event.WindowEvent e) { field.requestFocusInWindow(); }
        });
        show(d, owner);
        return result[0];
    }
}
