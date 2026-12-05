package com.parking.ui.panels;

import com.parking.exception.ParkingException;
import com.parking.model.Role;
import com.parking.model.User;
import com.parking.model.VehicleType;
import com.parking.ui.AppContext;
import com.parking.ui.BasePanel;
import com.parking.ui.ChipRenderer;
import com.parking.ui.Dialogs;
import com.parking.ui.Theme;
import com.parking.ui.Ui;
import com.parking.ui.widgets.FancyButton;
import com.parking.ui.widgets.StyledCombo;
import com.parking.ui.widgets.StyledField;
import com.parking.ui.widgets.Toast;
import com.parking.util.Validator;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.io.IOException;
import java.util.EnumMap;
import java.util.Map;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/** Administrator tools: staff accounts and tariff settings. */
public class AdminPanel extends BasePanel {

    private final DefaultTableModel model = new DefaultTableModel(new String[]{"Username", "Full name", "Role"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private final StyledField username = new StyledField("username (lowercase)");
    private final StyledField fullName = new StyledField("Full name");
    private final StyledField.Password password = new StyledField.Password();
    private final StyledCombo<Role> role = new StyledCombo<>();
    private final Map<VehicleType, StyledField> rates = new EnumMap<>(VehicleType.class);
    private final StyledField grace = new StyledField("minutes");
    private final StyledField cap = new StyledField("hours");
    private final StyledField weekend = new StyledField("percent");

    public AdminPanel(AppContext ctx) {
        super(ctx);
        add(pageHeader("Administration", "Staff accounts and tariff configuration.", null), BorderLayout.NORTH);

        Ui.styleTable(table);
        table.getColumnModel().getColumn(2).setCellRenderer(new ChipRenderer());
        for (Role r : Role.values()) role.addItem(r);
        JPanel add = Ui.clear(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.HORIZONTAL; c.weightx = 1; c.insets = new Insets(0, 4, 8, 4);
        c.gridy = 0; c.gridx = 0; add.add(username, c);
        c.gridx = 1; add.add(fullName, c);
        c.gridy = 1; c.gridx = 0; add.add(password, c);
        c.gridx = 1; add.add(role, c);
        FancyButton addBtn = new FancyButton("Add user", FancyButton.Kind.PRIMARY);
        FancyButton delBtn = new FancyButton("Delete selected", FancyButton.Kind.DANGER);
        JPanel b = Ui.clear(new FlowLayout(FlowLayout.LEFT, 8, 0));
        b.add(addBtn); b.add(delBtn);
        c.gridy = 2; c.gridx = 0; c.gridwidth = 2; add.add(b, c);
        addBtn.addActionListener(e -> addUser());
        delBtn.addActionListener(e -> deleteUser());
        password.setPreferredSize(new Dimension(200, 44));
        JPanel usersBody = Ui.clear(new BorderLayout(0, 12));
        JPanel tw = new JPanel(new BorderLayout());
        tw.setBorder(javax.swing.BorderFactory.createLineBorder(Theme.BORDER));
        javax.swing.JScrollPane sp = Ui.scroll(table);
        sp.getViewport().setBackground(Theme.SURFACE);
        tw.add(sp, BorderLayout.CENTER);
        usersBody.add(tw, BorderLayout.CENTER);
        usersBody.add(add, BorderLayout.SOUTH);

        JPanel t = Ui.clear(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL; g.weightx = 1; g.insets = new Insets(0, 4, 8, 4);
        int row = 0;
        for (VehicleType vt : VehicleType.values()) {
            StyledField f = new StyledField("rate per hour");
            rates.put(vt, f);
            g.gridy = row++; g.gridx = 0; t.add(fieldLabel(vt.getLabel().toUpperCase() + "  •  ₹ PER HOUR"), g);
            g.gridy = row++; t.add(f, g);
        }
        g.gridy = row++; t.add(fieldLabel("FREE GRACE PERIOD (MINUTES)"), g);
        g.gridy = row++; t.add(grace, g);
        g.gridy = row++; t.add(fieldLabel("DAILY CAP (MAX HOURS BILLED PER DAY)"), g);
        g.gridy = row++; t.add(cap, g);
        g.gridy = row++; t.add(fieldLabel("WEEKEND SURCHARGE (%)"), g);
        g.gridy = row++; t.add(weekend, g);
        FancyButton save = new FancyButton("Save tariff", FancyButton.Kind.SUCCESS);
        save.addActionListener(e -> saveSettings());
        g.gridy = row; g.fill = GridBagConstraints.NONE; g.anchor = GridBagConstraints.WEST; g.insets = new Insets(10, 4, 0, 4);
        t.add(save, g);
        JPanel tw2 = Ui.clear(new BorderLayout());
        tw2.add(t, BorderLayout.NORTH);

        JPanel grid = Ui.clear(new GridLayout(1, 2, 16, 0));
        grid.add(card("Staff accounts", "Administrators manage slots, users and tariff.", usersBody));
        grid.add(card("Tariff & policy", "Applied to every new bill immediately.", Ui.scroll(tw2)));
        add(grid, BorderLayout.CENTER);
    }

    @Override
    public void refresh() {
        model.setRowCount(0);
        for (User u : ctx.auth().getUsers()) model.addRow(new Object[]{u.getUsername(), u.getFullName(), u.getRole().getLabel()});
        var s = ctx.parking().getSettings();
        rates.forEach((vt, f) -> f.setText(trim(s.getRate(vt))));
        grace.setText(String.valueOf(s.getGraceMinutes()));
        cap.setText(String.valueOf(s.getDailyCapHours()));
        weekend.setText(String.valueOf(s.getWeekendSurchargePercent()));
    }

    private static String trim(double v) { return v == Math.rint(v) ? String.valueOf((long) v) : String.valueOf(v); }

    private void addUser() {
        try {
            ctx.auth().addUser(username.getText(), fullName.getText(), new String(password.getPassword()), (Role) role.getSelectedItem());
            username.setText(""); fullName.setText(""); password.setText("");
            ctx.toast("User created.", Toast.Kind.SUCCESS);
            refresh();
        } catch (ParkingException ex) {
            ctx.toast(ex.getMessage(), Toast.Kind.ERROR);
        }
    }

    private void deleteUser() {
        int r = table.getSelectedRow();
        if (r < 0) { ctx.toast("Select a user first.", Toast.Kind.INFO); return; }
        String u = (String) table.getValueAt(r, 0);
        if (!Dialogs.confirm(ctx.window(), "Delete " + u + "?", "This account will no longer be able to sign in.", "Delete", true)) return;
        try {
            ctx.auth().deleteUser(u);
            ctx.toast("User deleted.", Toast.Kind.SUCCESS);
            refresh();
        } catch (ParkingException ex) {
            ctx.toast(ex.getMessage(), Toast.Kind.ERROR);
        }
    }

    private void saveSettings() {
        try {
            var s = ctx.parking().getSettings();
            Map<VehicleType, Double> parsed = new EnumMap<>(VehicleType.class);
            for (VehicleType vt : VehicleType.values()) {
                parsed.put(vt, Validator.number(rates.get(vt).getText(), 1.0, 10000.0, vt.getLabel() + " rate"));
            }
            int gr = Validator.number(grace.getText(), 0, 120, "Grace period");
            int cp = Validator.number(cap.getText(), 1, 24, "Daily cap");
            int wk = Validator.number(weekend.getText(), 0, 200, "Weekend surcharge");
            parsed.forEach(s::setRate);
            s.setGraceMinutes(gr); s.setDailyCapHours(cp); s.setWeekendSurchargePercent(wk);
            ctx.parking().settingsChanged();
            ctx.toast("Tariff saved.", Toast.Kind.SUCCESS);
        } catch (ParkingException | IOException ex) {
            ctx.toast(ex.getMessage(), Toast.Kind.ERROR);
        }
    }
}
