package sdams.view;

import sdams.repository.DataStore;
import sdams.service.ValidationService;
import sdams.util.CsvExportUtil;
import sdams.util.StyleUtil;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;

@SuppressWarnings("serial")
final class RecordPanel extends JPanel {
    record Action(String label, Consumer<String[]> handler, Color color) { }
    private final DataStore store;
    private final String key;
    private final String title;
    private final String[] headers;
    private final Predicate<String[]> scope;
    private final boolean editable;
    private final boolean deletable;
    private final Map<Integer, String> fixedFields;
    private final List<Action> actions;
    private final JTable table;
    private final DefaultTableModel model;
    private final JTextField search = new JTextField(22);
    private final JLabel count = new JLabel("0 records");
    private List<String[]> visibleRows = new ArrayList<>();

    RecordPanel(DataStore store, String key, String title, Predicate<String[]> scope,
                boolean editable, boolean deletable, Map<Integer, String> fixedFields,
                List<Action> actions, boolean export) {
        super(new BorderLayout(8, 8));
        this.store = store;
        this.key = key;
        this.title = title;
        this.headers = DataStore.COLUMNS.get(key);
        this.scope = scope;
        this.editable = editable;
        this.deletable = deletable;
        this.fixedFields = fixedFields == null ? Map.of() : Map.copyOf(fixedFields);
        this.actions = actions == null ? List.of() : List.copyOf(actions);
        setBorder(new EmptyBorder(10, 10, 10, 10));
        setBackground(StyleUtil.LIGHT);

        JPanel top = new JPanel(new BorderLayout(8, 8));
        top.setOpaque(false);
        top.add(StyleUtil.heading(title), BorderLayout.NORTH);
        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        searchBar.setOpaque(false);
        searchBar.add(new JLabel("Search")); searchBar.add(search);
        JButton find = new JButton("Search"), refresh = new JButton("Refresh");
        StyleUtil.styleButton(find, StyleUtil.BLUE); StyleUtil.styleButton(refresh, Color.GRAY);
        searchBar.add(find); searchBar.add(refresh);
        top.add(searchBar, BorderLayout.CENTER);
        add(top, BorderLayout.NORTH);

        model = new DefaultTableModel(headers, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        table = StyleUtil.createTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(23);
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object value, boolean selected,
                                                                     boolean focus, int row, int column) {
                Component c = super.getTableCellRendererComponent(t, value, selected, focus, row, column);
                int modelRow = t.convertRowIndexToModel(row);
                String[] record = modelRow < visibleRows.size() ? visibleRows.get(modelRow) : null;
                boolean low = "equipment".equals(key) && record != null && isLowStock(record);
                c.setBackground(selected ? t.getSelectionBackground() : low ? new Color(255, 236, 190) : Color.WHITE);
                c.setForeground(selected ? t.getSelectionForeground() : Color.DARK_GRAY);
                return c;
            }
        });
        add(StyleUtil.tableScrollPane(table), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout(8, 8));
        bottom.setOpaque(false);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        buttons.setOpaque(false);
        if (editable) {
            addButton(buttons, "Add", StyleUtil.GREEN, e -> edit(null));
            addButton(buttons, "Update selected", StyleUtil.ORANGE, e -> {
                String[] row = selected();
                if (row == null) message("Select a record first.");
                else edit(row);
            });
        }
        if (deletable) addButton(buttons, "Delete selected", StyleUtil.RED, e -> delete());
        for (Action action : this.actions) {
            addButton(buttons, action.label(), action.color(), e -> {
                String[] row = selected();
                if (row == null) message("Select a record first.");
                else {
                    action.handler().accept(row.clone());
                    reload();
                }
            });
        }
        addButton(buttons, "Clear selection", Color.GRAY, e -> table.clearSelection());
        if (export) addButton(buttons, "Export CSV", StyleUtil.BLUE, e -> CsvExportUtil.export(this, table));
        bottom.add(buttons, BorderLayout.CENTER);
        bottom.add(count, BorderLayout.SOUTH);
        add(bottom, BorderLayout.SOUTH);

        find.addActionListener(e -> reload());
        search.addActionListener(e -> reload());
        refresh.addActionListener(e -> { search.setText(""); reload(); });
        reload();
    }

    void reload() {
        String[] selected = selected();
        String selectedId = selected == null ? null : selected[0];
        model.setRowCount(0);
        visibleRows = new ArrayList<>();
        String query = search.getText().trim().toLowerCase(Locale.ROOT);
        for (String[] row : store.rows(key)) {
            if (!scope.test(row)) continue;
            if (!query.isEmpty() && !String.join(" ", row).toLowerCase(Locale.ROOT).contains(query)) continue;
            visibleRows.add(row);
            Object[] display = row.clone();
            if ("equipment".equals(key) && isLowStock(row)) display[5] = row[5] + " - LOW STOCK";
            model.addRow(display);
            if (row[0].equals(selectedId)) {
                int index = model.getRowCount() - 1;
                table.setRowSelectionInterval(index, index);
            }
        }
        count.setText(summary());
        table.repaint();
    }

    JTable table() { return table; }

    private boolean isLowStock(String[] row) {
        try { return Integer.parseInt(row[3]) <= Integer.parseInt(row[4]); }
        catch (RuntimeException ex) { return false; }
    }

    private String summary() {
        String text = visibleRows.size() + " records";
        if (key.equals("payments")) {
            long paid = visibleRows.stream().filter(r -> r[7].equalsIgnoreCase("PAID")).count();
            long pending = visibleRows.size() - paid;
            BigDecimal revenue = visibleRows.stream().filter(r -> r[7].equalsIgnoreCase("PAID"))
                    .map(r -> {
                        try { return new BigDecimal(r[4]); }
                        catch (NumberFormatException ex) { return BigDecimal.ZERO; }
                    }).reduce(BigDecimal.ZERO, BigDecimal::add);
            text += "  |  Paid registrations: " + paid + "  |  Pending: " + pending + "  |  Revenue: RM " + revenue.toPlainString();
        } else if (key.equals("attendance")) {
            long present = visibleRows.stream().filter(r -> r[9].equalsIgnoreCase("PRESENT")).count();
            long absent = visibleRows.stream().filter(r -> r[9].equalsIgnoreCase("ABSENT")).count();
            long late = visibleRows.stream().filter(r -> r[9].equalsIgnoreCase("LATE")).count();
            text += "  |  Present: " + present + "  |  Absent: " + absent + "  |  Late: " + late;
        } else if (key.equals("equipment")) {
            long quantity = visibleRows.stream().mapToLong(r -> {
                try { return Long.parseLong(r[3]); } catch (NumberFormatException ex) { return 0; }
            }).sum();
            long low = visibleRows.stream().filter(this::isLowStock).count();
            text += "  |  Total quantity: " + quantity + "  |  Low stock: " + low;
        } else if (key.equals("users") && title.equals("Staff Report")) {
            long admins = visibleRows.stream().filter(r -> r[4].equals("ADMINISTRATOR")).count();
            long instructors = visibleRows.stream().filter(r -> r[4].equals("INSTRUCTOR")).count();
            long facilities = visibleRows.stream().filter(r -> r[4].equals("FACILITIES_OFFICER")).count();
            long attendance = visibleRows.stream().filter(r -> r[4].equals("ATTENDANCE_OFFICER")).count();
            long active = visibleRows.stream().filter(r -> r[7].equalsIgnoreCase("ACTIVE")).count();
            text += "  |  Admin: " + admins + "  |  Instructors: " + instructors + "  |  Facilities: "
                    + facilities + "  |  Attendance: " + attendance + "  |  Active staff: " + active;
        } else if (key.equals("ratings") && title.equals("Ratings Received")) {
            double average = visibleRows.stream().mapToInt(r -> {
                try { return Integer.parseInt(r[7]); } catch (NumberFormatException ex) { return 0; }
            }).average().orElse(0);
            text += "  |  Average rating: " + String.format(Locale.ROOT, "%.2f", average);
        }
        return text;
    }

    private void addButton(JPanel panel, String text, Color color, java.awt.event.ActionListener listener) {
        JButton button = new JButton(text);
        StyleUtil.styleButton(button, color);
        button.addActionListener(listener);
        panel.add(button);
    }

    private String[] selected() {
        int selected = table.getSelectedRow();
        if (selected < 0) return null;
        int index = table.convertRowIndexToModel(selected);
        return index < visibleRows.size() ? visibleRows.get(index) : null;
    }

    private void edit(String[] original) {
        if (original == null && !editable) return;
        boolean creating = original == null;
        if (!creating && key.equals("issues") && !original[8].equalsIgnoreCase("REPORTED")) {
            message("Only reported issues can be edited."); return;
        }
        JComponent[] fields = new JComponent[headers.length];
        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(3, 5, 3, 5); c.anchor = GridBagConstraints.WEST;
        for (int i = 0; i < headers.length; i++) {
            c.gridx = 0; c.gridy = i; form.add(new JLabel(headers[i]), c);
            String value = creating ? "" : original[i];
            boolean generatedId = creating && i == 0;
            boolean fixed = fixedFields.containsKey(i);
            if (key.equals("users") && i == 4 && title.equals("Manage Staff")) {
                JComboBox<String> role = new JComboBox<>(new String[]{"INSTRUCTOR", "FACILITIES_OFFICER", "ATTENDANCE_OFFICER"});
                role.setSelectedItem(value.isBlank() ? "INSTRUCTOR" : value);
                fields[i] = role;
            } else {
                JTextField field = new JTextField(23);
                field.setText(fixed && (creating || !key.equals("issues")) ? fixedFields.get(i) : value);
                field.setEditable(!generatedId && !fixed);
                fields[i] = field;
            }
            c.gridx = 1; form.add(fields[i], c);
        }
        JScrollPane scroll = new JScrollPane(form);
        scroll.setPreferredSize(new Dimension(560, Math.min(420, headers.length * 38 + 25)));
        while (JOptionPane.showConfirmDialog(this, scroll, (creating ? "Add " : "Update ") + key,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            String[] values = new String[fields.length];
            for (int i = 0; i < fields.length; i++) {
                values[i] = fields[i] instanceof JComboBox<?> combo
                        ? String.valueOf(combo.getSelectedItem()).trim() : ((JTextField) fields[i]).getText().trim();
            }
            if (!creating) values[0] = original[0];
            if (key.equals("users") && !creating && values[2].isBlank()) values[2] = original[2];
            String validation = validate(values, creating);
            if (validation != null) { message(validation); continue; }
            if (key.equals("classes") && !creating && !original[11].equalsIgnoreCase(values[11])
                    && values[11].equalsIgnoreCase("CANCELLED")
                    && JOptionPane.showConfirmDialog(this, "Cancel this class and keep its booking history?",
                    "Confirm class cancellation", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) continue;
            try {
                if (creating) {
                    values[0] = store.nextId(key);
                    store.add(key, values);
                } else {
                    if (key.equals("issues")) {
                        String[] current = store.rows("issues").stream().filter(r -> r[0].equals(original[0]))
                                .findFirst().orElseThrow(() -> new IllegalStateException("Issue no longer exists."));
                        if (!current[8].equalsIgnoreCase("REPORTED"))
                            throw new IllegalStateException("Only reported issues can be edited.");
                    }
                    store.update(key, original[0], values);
                }
                reload();
                message(creating ? "Record added successfully." : "Record updated successfully.");
                return;
            } catch (RuntimeException ex) {
                message(ex.getMessage() == null ? "The record could not be saved." : ex.getMessage());
            }
        }
    }

    private String validate(String[] values, boolean creating) {
        for (String value : values) {
            if (value == null || value.contains("|") || value.contains("\n") || value.contains("\r"))
                return "Fields must not contain | or line breaks.";
        }
        for (int i = 1; i < values.length; i++) {
            if (values[i].isBlank() && !(key.equals("users") && i == 2 && !creating)
                    && !(key.equals("issues") && i == 9))
                return headers[i] + " is required.";
        }
        if (key.equals("users")) {
            if (values[3].matches("\\d+")) return "Name cannot contain only numbers.";
            if (!values[5].replaceAll("\\D", "").matches("\\d{7,15}")) return "Enter a valid phone number.";
            if (!ValidationService.validEmail(values[6])) return "Enter a valid email address.";
        }
        try {
            if (key.equals("classes")) {
                if (!ValidationService.validDate(values[5]) || !ValidationService.validTime(values[6])) return "Use date yyyy-MM-dd and time HH:mm.";
                if (Integer.parseInt(values[7]) <= 0 || Integer.parseInt(values[8]) <= 0 || new BigDecimal(values[9]).signum() < 0)
                    return "Duration and capacity must be positive; fee cannot be negative.";
            } else if (key.equals("equipment")) {
                if (Integer.parseInt(values[3]) < 0 || Integer.parseInt(values[4]) < 0) return "Quantity and reorder level cannot be negative.";
            } else if (key.equals("ratings") && (Integer.parseInt(values[7]) < 1 || Integer.parseInt(values[7]) > 5)) {
                return "Rating score must be from 1 to 5.";
            } else if (key.equals("issues") && values[5].isBlank()) return "Issue description is required.";
        } catch (RuntimeException ex) {
            return "Enter valid numeric values for quantity, duration, capacity, fee, and score.";
        }
        return null;
    }

    private void delete() {
        String[] row = selected();
        if (row == null) { message("Select a record to delete."); return; }
        if (key.equals("issues")) {
            String[] current = store.rows("issues").stream().filter(r -> r[0].equals(row[0])).findFirst().orElse(null);
            if (current == null || !current[8].equalsIgnoreCase("REPORTED")) {
                message("Only reported issues can be deleted."); return;
            }
        }
        if (key.equals("users") && row[0].equals("USR001")) { message("The sample Manager account cannot be deleted here."); return; }
        if (key.equals("classes") && store.rows("bookings").stream().anyMatch(b -> b[3].equals(row[0]))) {
            message("This class has bookings and cannot be deleted. Cancel it instead."); return;
        }
        if (key.equals("bookings") && store.rows("payments").stream().anyMatch(p -> p[1].equals(row[0]))) {
            message("This booking has payment history and cannot be deleted. Change its status instead."); return;
        }
        if (key.equals("users") && referencedUser(row[0])) { message("This account has linked records and cannot be deleted."); return; }
        if (JOptionPane.showConfirmDialog(this, "Delete the selected record?", "Confirm deletion",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try { store.delete(key, row[0]); reload(); message("Record deleted."); }
        catch (RuntimeException ex) { message("The record could not be deleted."); }
    }

    private boolean referencedUser(String id) {
        return store.rows("classes").stream().anyMatch(r -> r[3].equals(id))
                || store.rows("bookings").stream().anyMatch(r -> r[1].equals(id))
                || store.rows("issues").stream().anyMatch(r -> r[1].equals(id));
    }

    static void message(String text) {
        JOptionPane.showMessageDialog(null, text, "SDAMS", JOptionPane.INFORMATION_MESSAGE);
    }
}
