package com.parking.ui.panels;

import com.parking.model.Ticket;
import com.parking.ui.AppContext;
import com.parking.ui.BasePanel;
import com.parking.ui.ChipRenderer;
import com.parking.ui.Icons;
import com.parking.ui.Theme;
import com.parking.ui.Ui;
import com.parking.ui.widgets.FancyButton;
import com.parking.ui.widgets.StyledCombo;
import com.parking.ui.widgets.StyledField;
import com.parking.ui.widgets.Toast;
import com.parking.util.Format;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

/** Searchable, filterable list of every parking ticket with CSV export. */
public class HistoryPanel extends BasePanel {

    private static final String[] COLS = {"Ticket", "Vehicle", "Owner", "Bay", "Entry", "Exit", "Duration", "Fee", "Payment", "Status"};

    private final StyledField search = new StyledField("Search plate, owner, ticket, bay...");
    private final StyledCombo<String> status = new StyledCombo<>();
    private final StyledCombo<String> period = new StyledCombo<>();
    private final DefaultTableModel model = new DefaultTableModel(COLS, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private final JLabel summary = Ui.label(" ", 13, Font.BOLD, Theme.TEXT);
    private List<Ticket> shown = List.of();

    public HistoryPanel(AppContext ctx) {
        super(ctx);
        FancyButton export = new FancyButton("Export CSV", Icons.nav("download", 16, Theme.PRIMARY_DARK), FancyButton.Kind.SOFT);
        export.addActionListener(e -> export());
        add(pageHeader("Parking history", "Every ticket ever issued, searchable and exportable.", export), BorderLayout.NORTH);

        status.addItem("All statuses"); status.addItem("Active"); status.addItem("Completed");
        period.addItem("All time"); period.addItem("Today"); period.addItem("Last 7 days"); period.addItem("Last 30 days");
        status.setPreferredSize(new Dimension(170, 42));
        period.setPreferredSize(new Dimension(170, 42));
        search.setPreferredSize(new Dimension(340, 42));
        status.addActionListener(e -> reload());
        period.addActionListener(e -> reload());
        search.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { reload(); }
            @Override public void removeUpdate(DocumentEvent e) { reload(); }
            @Override public void changedUpdate(DocumentEvent e) { reload(); }
        });

        Ui.styleTable(table);
        table.getColumnModel().getColumn(9).setCellRenderer(new ChipRenderer());
        int[] widths = {90, 125, 140, 70, 130, 130, 85, 70, 80, 105};
        for (int i = 0; i < widths.length; i++) table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        JPanel filters = Ui.clear(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filters.add(search); filters.add(status); filters.add(period);
        JPanel body = Ui.clear(new BorderLayout(0, 12));
        body.add(filters, BorderLayout.NORTH);
        JPanel tw = new JPanel(new BorderLayout());
        tw.setBorder(javax.swing.BorderFactory.createLineBorder(Theme.BORDER));
        javax.swing.JScrollPane sp = Ui.scroll(table);
        sp.getViewport().setBackground(Theme.SURFACE);
        tw.add(sp, BorderLayout.CENTER);
        body.add(tw, BorderLayout.CENTER);
        summary.setBorder(new EmptyBorder(2, 4, 0, 0));
        body.add(summary, BorderLayout.SOUTH);
        add(card("All tickets", null, body), BorderLayout.CENTER);
    }

    @Override
    public void refresh() { reload(); }

    private void reload() {
        String q = search.getText().trim().toLowerCase();
        String st = (String) status.getSelectedItem();
        LocalDateTime from = switch ((String) period.getSelectedItem()) {
            case "Today" -> LocalDate.now().atStartOfDay();
            case "Last 7 days" -> LocalDate.now().minusDays(6).atStartOfDay();
            case "Last 30 days" -> LocalDate.now().minusDays(29).atStartOfDay();
            default -> null;
        };
        shown = ctx.parking().getAllTickets().stream()
                .filter(t -> "All statuses".equals(st) || ("Active".equals(st) == t.isActive()))
                .filter(t -> from == null || !t.getEntryTime().isBefore(from))
                .filter(t -> q.isEmpty() || (t.getId() + " " + t.getPlate() + " " + t.getVehicle().getOwnerName() + " "
                        + t.getSlotId() + " " + t.getType().getLabel()).toLowerCase().contains(q))
                .sorted(Comparator.comparing(Ticket::getEntryTime).reversed())
                .toList();
        model.setRowCount(0);
        double revenue = 0;
        for (Ticket t : shown) {
            model.addRow(new Object[]{t.getId(), t.getPlate(), t.getVehicle().getOwnerName(), t.getSlotId(),
                    Format.shortDateTime(t.getEntryTime()), Format.shortDateTime(t.getExitTime()), Format.duration(t.getDuration()),
                    t.isActive() ? "-" : Format.money(t.getFee()), t.isActive() ? "-" : t.getPaymentMethod(),
                    t.isActive() ? "Active" : "Completed"});
            revenue += t.getFee();
        }
        summary.setText(shown.size() + " tickets   •   " + Format.money(revenue) + " collected");
    }

    private void export() {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("parking-history-" + LocalDate.now() + ".csv"));
        if (fc.showSaveDialog(ctx.window()) != JFileChooser.APPROVE_OPTION) return;
        try (BufferedWriter w = Files.newBufferedWriter(fc.getSelectedFile().toPath(), StandardCharsets.UTF_8)) {
            w.write("Ticket,Vehicle,Type,Owner,Bay,Entry,Exit,Duration,Fee,Payment,Status,Owner phone,Served by");
            w.newLine();
            for (Ticket t : shown) {
                String[] f = {t.getId(), t.getPlate(), t.getType().getLabel(), t.getVehicle().getOwnerName(), t.getSlotId(),
                        t.getEntryTime().toString(), t.getExitTime() == null ? "" : t.getExitTime().toString(),
                        t.getDuration().toMinutes() + " min", String.valueOf(t.getFee()), t.getPaymentMethod(),
                        t.isActive() ? "Active" : "Completed", t.getVehicle().getPhone(), t.getServedBy()};
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < f.length; i++) sb.append(i > 0 ? "," : "").append('"').append(f[i].replace("\"", "\"\"")).append('"');
                w.write(sb.toString());
                w.newLine();
            }
            ctx.toast("Exported " + shown.size() + " rows to " + fc.getSelectedFile().getName(), Toast.Kind.SUCCESS);
        } catch (IOException ex) {
            ctx.toast("Could not write file: " + ex.getMessage(), Toast.Kind.ERROR);
        }
    }
}
