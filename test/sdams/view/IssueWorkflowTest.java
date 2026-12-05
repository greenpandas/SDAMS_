package sdams.view;

import sdams.repository.DataStore;
import sdams.service.AuthenticationService;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

public final class IssueWorkflowTest {
    private IssueWorkflowTest() { }

    public static void main(String[] args) throws Exception {
        CountDownLatch finished = new CountDownLatch(1);
        AtomicReference<Throwable> failure = new AtomicReference<>();
        SwingUtilities.invokeLater(() -> {
            DataStore store = new DataStore();
            AuthenticationService auth = new AuthenticationService(store);
            DashboardFrame instructor = DashboardFrame.forUser(
                    auth.authenticate("instructor", "Instructor123").orElseThrow(), store, () -> { });
            DashboardFrame officer = DashboardFrame.forUser(
                    auth.authenticate("facilities", "Facilities123").orElseThrow(), store, () -> { });
            DashboardFrame student = DashboardFrame.forUser(
                    auth.authenticate("student", "Student123").orElseThrow(), store, () -> { });
            String id = store.nextId("issues");
            instructor.setVisible(true);
            JTabbedPane instructorTabs = find(instructor, JTabbedPane.class).get(0);
            instructorTabs.setSelectedIndex(instructorTabs.indexOfTab("Issue Facility Problem"));
            int[] step = {0};
            Timer timer = new Timer(75, null);
            timer.setCoalesce(false);
            timer.addActionListener(event -> {
                try {
                    switch (step[0]) {
                        case 0 -> { step[0]++; click(instructorTabs.getSelectedComponent(), "Add"); }
                        case 1 -> {
                            JDialog dialog = dialog("Add issues");
                            if (dialog == null) return;
                            List<JTextField> fields = find(dialog, JTextField.class);
                            check(fields.size() == 10, "Issue form fields missing");
                            fields.get(3).setText("Training room");
                            fields.get(4).setText("FACILITY");
                            fields.get(7).setText("HIGH");
                            step[0]++; click(dialog, "OK");
                        }
                        case 2 -> {
                            JDialog dialog = dialog("SDAMS");
                            if (dialog == null) return;
                            check(hasText(dialog, "Description is required."), "Expected description validation");
                            step[0]++; click(dialog, "OK");
                        }
                        case 3 -> {
                            JDialog dialog = dialog("Add issues");
                            if (dialog == null) return;
                            List<JTextField> fields = find(dialog, JTextField.class);
                            check(fields.get(3).getText().equals("Training room"), "Issue form lost entered values");
                            fields.get(5).setText("The door handle needs repair.");
                            step[0]++; click(dialog, "OK");
                        }
                        case 4 -> {
                            JDialog dialog = dialog("SDAMS");
                            if (dialog == null) return;
                            check(hasText(dialog, "Record added successfully."), "Issue was not created");
                            step[0]++; click(dialog, "OK");
                        }
                        case 5 -> {
                            officer.setVisible(true);
                            JTabbedPane tabs = find(officer, JTabbedPane.class).get(0);
                            tabs.setSelectedIndex(tabs.indexOfTab("Facility Problem Management"));
                            JTable table = find(tabs.getSelectedComponent(), JTable.class).get(0);
                            select(table, id);
                            step[0]++; click(tabs.getSelectedComponent(), "Process issue");
                        }
                        case 6 -> {
                            JDialog dialog = dialog("Update facility issue");
                            if (dialog == null) return;
                            find(dialog, JComboBox.class).get(0).setSelectedItem("RESOLVED");
                            find(dialog, JTextField.class).get(0).setText("abc");
                            step[0]++; click(dialog, "OK");
                        }
                        case 7 -> {
                            JDialog dialog = dialog("SDAMS");
                            if (dialog == null) return;
                            check(hasText(dialog, "Add meaningful remarks"), "Expected remarks validation");
                            step[0]++; click(dialog, "OK");
                        }
                        case 8 -> {
                            JDialog dialog = dialog("Update facility issue");
                            if (dialog == null) return;
                            JTextField remarks = find(dialog, JTextField.class).get(0);
                            check(remarks.getText().equals("abc"), "Remarks were cleared after validation");
                            check(find(dialog, JComboBox.class).get(0).getSelectedItem().equals("RESOLVED"),
                                    "Issue status was cleared after validation");
                            remarks.setText("Repaired | tested");
                            step[0]++; click(dialog, "OK");
                        }
                        case 9 -> {
                            JDialog dialog = dialog("SDAMS");
                            if (dialog == null) return;
                            check(hasText(dialog, "Remarks cannot contain"), "Expected delimiter validation");
                            step[0]++; click(dialog, "OK");
                        }
                        case 10 -> {
                            JDialog dialog = dialog("Update facility issue");
                            if (dialog == null) return;
                            JTextField remarks = find(dialog, JTextField.class).get(0);
                            check(remarks.getText().equals("Repaired | tested"), "Remarks were not preserved");
                            remarks.setText("Repaired and tested.");
                            step[0]++; click(dialog, "OK");
                        }
                        case 11 -> {
                            JDialog dialog = dialog("SDAMS");
                            if (dialog == null) return;
                            check(hasText(dialog, "Facility issue updated."), "Issue update failed");
                            step[0]++; click(dialog, "OK");
                        }
                        case 12 -> {
                            RecordPanel panel = (RecordPanel) instructorTabs.getSelectedComponent();
                            panel.reload();
                            JTable table = panel.table();
                            select(table, id);
                            int row = table.getSelectedRow();
                            check(table.getValueAt(row, 8).equals("RESOLVED"), "Instructor cannot see resolved status");
                            check(table.getValueAt(row, 9).equals("Repaired and tested."), "Instructor cannot see remarks");
                            step[0]++; click(panel, "Update selected");
                        }
                        case 13 -> {
                            JDialog dialog = dialog("SDAMS");
                            if (dialog == null) return;
                            check(hasText(dialog, "Only reported issues can be edited."), "Processed issue edit was not blocked");
                            step[0]++; click(dialog, "OK");
                        }
                        case 14 -> {
                            student.setVisible(true);
                            JTabbedPane tabs = find(student, JTabbedPane.class).get(0);
                            tabs.setSelectedIndex(tabs.indexOfTab("Instructor Rating"));
                            JTable table = find(tabs.getSelectedComponent(), JTable.class).get(0);
                            select(table, "BKG008", 1);
                            step[0]++; click(tabs.getSelectedComponent(), "Rate instructor");
                        }
                        case 15 -> {
                            JDialog dialog = dialog("Rate instructor");
                            if (dialog == null) return;
                            List<JTextField> fields = find(dialog, JTextField.class);
                            fields.get(0).setText("6"); fields.get(1).setText("Useful class");
                            step[0]++; click(dialog, "OK");
                        }
                        case 16 -> {
                            JDialog dialog = dialog("SDAMS");
                            if (dialog == null) return;
                            check(hasText(dialog, "score from 1 to 5"), "Expected rating validation");
                            step[0]++; click(dialog, "OK");
                        }
                        case 17 -> {
                            JDialog dialog = dialog("Rate instructor");
                            if (dialog == null) return;
                            List<JTextField> fields = find(dialog, JTextField.class);
                            check(fields.get(0).getText().equals("6") && fields.get(1).getText().equals("Useful class"),
                                    "Rating form lost entered values");
                            fields.get(0).setText("5");
                            step[0]++; click(dialog, "OK");
                        }
                        case 18 -> {
                            JDialog dialog = dialog("SDAMS");
                            if (dialog == null) return;
                            check(hasText(dialog, "rating was submitted"), "Rating was not submitted");
                            step[0]++; click(dialog, "OK");
                        }
                        case 19 -> {
                            timer.stop(); instructor.dispose(); officer.dispose(); student.dispose(); finished.countDown();
                        }
                        default -> throw new AssertionError("Unexpected step");
                    }
                } catch (Throwable ex) {
                    timer.stop(); failure.set(ex);
                    for (Window window : Window.getWindows()) window.dispose();
                    finished.countDown();
                }
            });
            timer.start();
        });
        if (!finished.await(20, TimeUnit.SECONDS)) throw new AssertionError("Issue workflow timed out");
        if (failure.get() != null) throw new AssertionError("Issue workflow failed", failure.get());
        System.out.println("Issue, officer remarks and rating validation retry checks passed.");
    }

    private static JDialog dialog(String title) {
        for (Window window : Window.getWindows())
            if (window instanceof JDialog dialog && dialog.isShowing() && dialog.getTitle().equals(title)) return dialog;
        return null;
    }

    private static void select(JTable table, String id) {
        select(table, id, 0);
    }

    private static void select(JTable table, String id, int column) {
        for (int i = 0; i < table.getRowCount(); i++)
            if (id.equals(table.getValueAt(i, column))) { table.setRowSelectionInterval(i, i); return; }
        throw new AssertionError("Record not found: " + id);
    }

    private static void click(Component root, String text) {
        for (JButton button : find(root, JButton.class))
            if (text.equals(button.getText())) { button.doClick(); return; }
        throw new AssertionError("Button not found: " + text);
    }

    private static boolean hasText(Component root, String text) {
        return find(root, JLabel.class).stream().anyMatch(label -> label.getText() != null && label.getText().contains(text));
    }

    private static <T extends Component> List<T> find(Component root, Class<T> type) {
        List<T> result = new ArrayList<>();
        if (type.isInstance(root)) result.add(type.cast(root));
        if (root instanceof Container container)
            for (Component child : container.getComponents()) result.addAll(find(child, type));
        return result;
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
