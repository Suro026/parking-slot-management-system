package com.parking.ui.panels;

import com.parking.exception.ParkingException;
import com.parking.model.Ticket;
import com.parking.service.ParkingService;
import com.parking.ui.AppContext;
import com.parking.ui.BasePanel;
import com.parking.ui.Icons;
import com.parking.ui.Theme;
import com.parking.ui.TicketDialog;
import com.parking.ui.Ui;
import com.parking.ui.widgets.FancyButton;
import com.parking.ui.widgets.StyledCombo;
import com.parking.ui.widgets.StyledField;
import com.parking.ui.widgets.Toast;
import com.parking.util.Format;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.RowFilter;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

/** Check-out: find a parked vehicle, preview the live fee and collect payment. */
public class ExitPanel extends BasePanel {

    private final StyledField search = new StyledField("Search by vehicle number or ticket no.");
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Ticket", "Vehicle", "Bay", "Entered", "Parked", "Fee"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private final TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
    private final JLabel amount = Ui.label(Format.money(0), 40, Font.BOLD, Theme.TEXT);
    private final JLabel tariff = Ui.label("Select a vehicle", 12, Font.PLAIN, Theme.MUTED);
    private final JPanel details = Ui.clear(new GridBagLayout());
    private final StyledCombo<String> pay = new StyledCombo<>();
    private final FancyButton collect = new FancyButton("Collect payment & check-out", Icons.nav("wallet", 16, Color.WHITE), FancyButton.Kind.SUCCESS);
    private String selectedId;
    private boolean rebuilding;

    public ExitPanel(AppContext ctx) {
        super(ctx);
        add(pageHeader("Vehicle check-out", "Pick a parked vehicle, confirm the fee and release the bay.", null), BorderLayout.NORTH);

        Ui.styleTable(table);
        table.setAutoCreateRowSorter(false);
        table.setRowSorter(sorter);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        int[] cw = {80, 125, 70, 130, 85, 75};
        for (int i = 0; i < cw.length; i++) table.getColumnModel().getColumn(i).setPreferredWidth(cw[i]);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        table.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting() && !rebuilding) onSelect(); });
        search.getDocument().addDocumentListener(new DocumentListener() {
            void f() {
                String q = search.getText().trim().replaceAll("[\\s-]", "");
                sorter.setRowFilter(q.isEmpty() ? null : RowFilter.regexFilter("(?i)" + java.util.regex.Pattern.quote(q), 0, 1, 2));
                if (table.getRowCount() == 1) table.setRowSelectionInterval(0, 0);
            }
            @Override public void insertUpdate(DocumentEvent e) { f(); }
            @Override public void removeUpdate(DocumentEvent e) { f(); }
            @Override public void changedUpdate(DocumentEvent e) { f(); }
        });

        JPanel listBody = Ui.clear(new BorderLayout(0, 12));
        listBody.add(search, BorderLayout.NORTH);
        JPanel tableWrap = new JPanel(new BorderLayout());
        tableWrap.setBorder(javax.swing.BorderFactory.createLineBorder(Theme.BORDER));
        javax.swing.JScrollPane sp = Ui.scroll(table);
        sp.getViewport().setBackground(Theme.SURFACE);
        tableWrap.add(sp, BorderLayout.CENTER);
        listBody.add(tableWrap, BorderLayout.CENTER);
        JPanel left = card("Currently parked", "Click a row to bill it", listBody);

        pay.addItem("Cash"); pay.addItem("UPI"); pay.addItem("Card");
        collect.setEnabled(false);
        collect.addActionListener(e -> checkout());
        JPanel bill = Ui.clear(new BorderLayout(0, 14));
        JPanel top = Ui.clear(new BorderLayout());
        top.add(Ui.label("AMOUNT DUE", 11, Font.BOLD, Theme.MUTED), BorderLayout.NORTH);
        top.add(amount, BorderLayout.CENTER);
        top.add(tariff, BorderLayout.SOUTH);
        bill.add(top, BorderLayout.NORTH);
        JPanel detailsWrap = Ui.clear(new BorderLayout());
        detailsWrap.add(details, BorderLayout.NORTH);
        bill.add(detailsWrap, BorderLayout.CENTER);
        JPanel bottom = Ui.clear(new BorderLayout(0, 8));
        bottom.add(fieldLabel("PAYMENT METHOD"), BorderLayout.NORTH);
        bottom.add(pay, BorderLayout.CENTER);
        JPanel bw = Ui.clear(new BorderLayout());
        bw.setBorder(new EmptyBorder(8, 0, 0, 0));
        bw.add(collect, BorderLayout.CENTER);
        bottom.add(bw, BorderLayout.SOUTH);
        bill.add(bottom, BorderLayout.SOUTH);
        JPanel right = card("Billing", "Fee is calculated up to this moment", bill);
        right.setPreferredSize(new Dimension(380, 0));

        JPanel row = Ui.clear(new BorderLayout(16, 0));
        row.add(left, BorderLayout.CENTER);
        row.add(right, BorderLayout.EAST);
        add(row, BorderLayout.CENTER);

        new Timer(15000, e -> { if (isShowing()) refresh(); }).start();
    }

    /** Called when navigating here from another page with a ticket already chosen. */
    public void select(String ticketId) { selectedId = ticketId; }

    @Override
    public void onShow() {
        search.setText("");
        refresh();
    }

    @Override
    public void refresh() {
        ParkingService ps = ctx.parking();
        rebuilding = true;
        model.setRowCount(0);
        for (Ticket t : ps.getActiveTickets()) {
            ParkingService.Quote q = ps.quote(t);
            model.addRow(new Object[]{t.getId(), t.getPlate(), t.getSlotId(),
                    Format.shortDateTime(t.getEntryTime()), Format.duration(q.parked()), Format.money(q.amount())});
        }
        rebuilding = false;
        if (selectedId != null) {
            for (int i = 0; i < table.getRowCount(); i++) {
                if (selectedId.equals(table.getValueAt(i, 0))) { table.setRowSelectionInterval(i, i); break; }
            }
        }
        onSelect();
    }

    private void onSelect() {
        int r = table.getSelectedRow();
        details.removeAll();
        if (r < 0) {
            amount.setText(Format.money(0));
            tariff.setText("Select a vehicle from the list");
            collect.setEnabled(false);
            selectedId = null;
            details.revalidate(); details.repaint();
            return;
        }
        selectedId = (String) table.getValueAt(r, 0);
        Ticket t = ctx.parking().findActiveTicket(selectedId).orElse(null);
        if (t == null) { selectedId = null; return; }
        ParkingService.Quote q = ctx.parking().quote(t);
        amount.setText(Format.money(q.amount()));
        tariff.setText(q.tariff() + " tariff • " + Format.money(q.hourlyRate()) + "/hour");
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = 0; c.insets = new Insets(5, 0, 5, 0);
        row(c, "Vehicle", t.getPlate());
        row(c, "Owner", t.getVehicle().getOwnerName());
        row(c, "Phone", t.getVehicle().getPhone());
        row(c, "Bay", t.getSlotId());
        row(c, "Entered", t.getEntryTime().format(Format.DATE_TIME));
        row(c, "Parked for", Format.duration(q.parked()));
        collect.setEnabled(true);
        details.revalidate(); details.repaint();
    }

    private void row(GridBagConstraints c, String k, String v) {
        c.gridx = 0; c.weightx = 0; c.anchor = GridBagConstraints.WEST; c.fill = GridBagConstraints.NONE;
        details.add(Ui.label(k, 13, Font.PLAIN, Theme.MUTED), c);
        c.gridx = 1; c.weightx = 1; c.anchor = GridBagConstraints.EAST; c.fill = GridBagConstraints.HORIZONTAL;
        JLabel l = Ui.label(v, 13, Font.BOLD, Theme.TEXT);
        l.setHorizontalAlignment(SwingConstants.RIGHT);
        details.add(l, c);
        c.gridy++;
    }

    private void checkout() {
        if (selectedId == null) return;
        try {
            Ticket t = ctx.parking().checkOut(selectedId, (String) pay.getSelectedItem());
            selectedId = null;
            ctx.toast("Checked out " + t.getPlate() + " • " + Format.money(t.getFee()) + " collected.", Toast.Kind.SUCCESS);
            TicketDialog.show(ctx.window(), t, true);
        } catch (ParkingException ex) {
            ctx.toast(ex.getMessage(), Toast.Kind.ERROR);
        }
    }
}
