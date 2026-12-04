package sdams.view;

import sdams.repository.DataStore;
import sdams.model.*;
import sdams.service.DomainModelFactory;
import sdams.util.StyleUtil;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.*;
import java.util.List;

@SuppressWarnings("serial")
final class AttendancePanel extends JPanel {
    private final DataStore store;
    private final DomainModelFactory models;
    private final JComboBox<String> classes = new JComboBox<>();
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Booking ID", "Student ID", "Student Name", "Class Name", "Attendance Status"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(model);
    private final JComboBox<String> status = new JComboBox<>(new String[]{"PRESENT", "ABSENT", "LATE"});
    private final JLabel summary = new JLabel("Select a class to load active registrations.");
    private List<String[]> bookings = new ArrayList<>();

    AttendancePanel(DataStore store) {
        super(new BorderLayout(8, 8));
        this.store = store;
        this.models = new DomainModelFactory(store);
        setBorder(new EmptyBorder(14, 14, 14, 14));
        setBackground(StyleUtil.LIGHT);
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        top.setOpaque(false);
        top.add(StyleUtil.heading("Manage Class Attendance"));
        top.add(new JLabel("Class"));
        top.add(classes);
        JButton refresh = new JButton("Refresh classes");
        StyleUtil.styleButton(refresh, StyleUtil.BLUE);
        top.add(refresh);
        add(top, BorderLayout.NORTH);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        add(new JScrollPane(table), BorderLayout.CENTER);
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        bottom.setOpaque(false);
        JButton save = new JButton("Save / correct selected");
        StyleUtil.styleButton(save, StyleUtil.GREEN);
        bottom.add(new JLabel("Mark as")); bottom.add(status); bottom.add(save); bottom.add(summary);
        add(bottom, BorderLayout.SOUTH);
        refresh.addActionListener(e -> refresh());
        classes.addActionListener(e -> loadBookings());
        save.addActionListener(e -> saveAttendance());
        refresh();
    }

    void refresh() {
        String old = (String) classes.getSelectedItem();
        classes.removeAllItems();
        for (String[] clazz : store.rows("classes")) {
            if (!clazz[11].equals("CANCELLED")
                    && store.rows("bookings").stream().anyMatch(b -> b[3].equals(clazz[0]) && b[6].equals("ACTIVE"))) {
                classes.addItem(clazz[0] + " - " + clazz[1] + " (" + clazz[5] + ")");
            }
        }
        if (old != null) classes.setSelectedItem(old);
        loadBookings();
    }

    private void loadBookings() {
        model.setRowCount(0);
        bookings.clear();
        String selection = (String) classes.getSelectedItem();
        if (selection == null) { summary.setText("No classes with active registrations."); return; }
        String classId = selection.substring(0, selection.indexOf(" - "));
        for (String[] booking : store.rows("bookings")) {
            if (!booking[3].equals(classId) || !booking[6].equals("ACTIVE")) continue;
            bookings.add(booking);
            String attendance = store.rows("attendance").stream().filter(a -> a[1].equals(booking[0]))
                    .map(a -> a[9]).findFirst().orElse("NOT RECORDED");
            model.addRow(new Object[]{booking[0], booking[1], booking[2], booking[4], attendance});
        }
        summary.setText(bookings.size() + " registered student(s)");
    }

    private void saveAttendance() {
        int selected = table.getSelectedRow();
        if (selected < 0 || selected >= bookings.size()) { RecordPanel.message("Select a registered student first."); return; }
        String[] booking = bookings.get(table.convertRowIndexToModel(selected));
        String[] clazz = store.rows("classes").stream().filter(c -> c[0].equals(booking[3])).findFirst().orElse(null);
        if (clazz == null) { RecordPanel.message("Class record not found."); return; }
        if (LocalDate.now().isBefore(LocalDate.parse(clazz[5]))) {
            RecordPanel.message("Attendance can only be recorded on or after the class date."); return;
        }
        String marked = String.valueOf(status.getSelectedItem());
        String[] existing = store.rows("attendance").stream().filter(a -> a[1].equals(booking[0])).findFirst().orElse(null);
        Attendance domainAttendance = new Attendance(existing == null ? store.nextId("attendance") : existing[0],
                models.booking(booking), models.student(booking[1]), models.trainingClass(clazz),
                models.instructor(clazz[3]), marked, LocalDate.now());
        String[] values = existing == null
                ? new String[]{domainAttendance.getId(), domainAttendance.getBooking().getId(),
                    domainAttendance.getStudent().getId(), domainAttendance.getStudent().getFullName(),
                    domainAttendance.getTrainingClass().getId(), domainAttendance.getTrainingClass().getName(),
                    domainAttendance.getInstructor().getId(), domainAttendance.getTrainingClass().getDiscipline(),
                    domainAttendance.getTrainingClass().getDate().toString(), domainAttendance.getStatus(),
                    domainAttendance.getRecordedDate().toString()}
                : existing.clone();
        values[9] = marked;
        values[10] = domainAttendance.getRecordedDate().toString();
        try {
            if (existing == null) store.add("attendance", values);
            else store.update("attendance", existing[0], values);
            loadBookings();
            RecordPanel.message(existing == null ? "Attendance recorded." : "Attendance corrected.");
        } catch (RuntimeException ex) { RecordPanel.message("Attendance could not be saved."); }
    }
}
