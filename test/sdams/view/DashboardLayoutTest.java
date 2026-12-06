package sdams.view;

import sdams.model.User;
import sdams.repository.DataStore;
import sdams.service.AuthenticationService;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public final class DashboardLayoutTest {
    private DashboardLayoutTest() { }

    public static void main(String[] args) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            DataStore store = new DataStore();
            AuthenticationService authentication = new AuthenticationService(store);
            String[][] accounts = {
                    {"manager", "1"}, {"admin", "2"},
                    {"student", "4"}, {"instructor", "3"},
                    {"facilities", "5"}, {"attendance", "6"}
            };
            int tableCount = 0;
            for (String[] account : accounts) {
                User user = authentication.authenticate(account[0], account[1]).orElseThrow();
                DashboardFrame dashboard = DashboardFrame.forUser(user, store, () -> { });
                dashboard.setVisible(true);
                try {
                    JTabbedPane tabs = find(dashboard, JTabbedPane.class).get(0);
                    if (account[0].equals("attendance")) {
                        check(tabs.indexOfTab("Manage Class Attendance") >= 0, "Attendance entry tab missing");
                        check(tabs.indexOfTab("Attendance Records") < 0 && tabs.indexOfTab("Attendance Report") < 0,
                                "Duplicate attendance tabs remain");
                        int index = tabs.indexOfTab("Attendance Attendance");
                        check(index >= 0, "Combined attendance tab missing");
                        tabs.setSelectedIndex(index);
                        Component report = tabs.getSelectedComponent();
                        JTable attendance = find(report, JTable.class).get(0);
                        check(attendance.getRowCount() == store.rows("attendance").size(), "Attendance rows missing");
                        check(find(report, JButton.class).stream().anyMatch(button -> button.getText().equals("Export CSV")),
                                "Attendance CSV export missing");
                        JTextField search = find(report, JTextField.class).get(0);
                        search.setText("no-such-attendance-record");
                        search.postActionEvent();
                        check(attendance.getRowCount() == 0, "Attendance search did not filter rows");
                        find(report, JButton.class).stream().filter(button -> button.getText().equals("Refresh"))
                                .findFirst().orElseThrow().doClick();
                        check(attendance.getRowCount() == store.rows("attendance").size(), "Attendance refresh failed");
                        tabs.setSelectedIndex(0);
                    }
                    JPanel overview = (JPanel) tabs.getComponentAt(0);
                    JPanel cards = (JPanel) ((BorderLayout) overview.getLayout()).getLayoutComponent(BorderLayout.CENTER);
                    JLabel welcome = (JLabel) ((BorderLayout) overview.getLayout()).getLayoutComponent(BorderLayout.NORTH);
                    check(welcome.getHorizontalAlignment() == SwingConstants.CENTER,
                            "Welcome heading is not centered for " + account[0]);
                    List<JPanel> bars = new ArrayList<>();
                    for (Component component : cards.getComponents())
                        if (component instanceof JPanel bar) bars.add(bar);
                    check(bars.size() >= 4, "Missing overview bars for " + account[0]);
                    check(((BorderLayout) overview.getLayout()).getLayoutComponent(BorderLayout.SOUTH) == null,
                            "Unexpected overview panel for " + account[0]);
                    for (int[] size : new int[][]{{900, 600}, {1120, 720}}) {
                        dashboard.setSize(size[0], size[1]);
                        dashboard.validate();
                        check(Math.abs((2 * welcome.getX() + welcome.getWidth())
                                        - (2 * cards.getX() + cards.getWidth())) <= 1,
                                "Welcome and bars do not share a center for " + account[0]);
                        int previousBottom = 0;
                        for (JPanel bar : bars) {
                            check(bar.getWidth() == 520 && bar.getHeight() == 60,
                                    "Overview bar size incorrect for " + account[0]);
                            check(Math.abs(2 * bar.getX() + bar.getWidth() - cards.getWidth()) <= 1
                                            && bar.getY() >= previousBottom,
                                    "Overview bars are not centered and stacked for " + account[0]
                                            + ": " + bar.getBounds() + ", container " + cards.getSize());
                            check(bar.getY() + bar.getHeight() <= cards.getHeight()
                                            && bar.getX() + bar.getWidth() < cards.getWidth(),
                                    "Overview bar clipped or too wide for " + account[0]);
                            for (JLabel label : find(bar, JLabel.class))
                                check(label.getFontMetrics(label.getFont()).stringWidth(label.getText()) <= label.getWidth(),
                                        "Overview text clipped for " + account[0] + ": " + label.getText());
                            previousBottom = bar.getY() + bar.getHeight();
                        }
                    }
                    for (int i = 1; i < tabs.getTabCount(); i++) {
                        tabs.setSelectedIndex(i);
                        dashboard.validate();
                        for (JTable table : find(tabs.getComponentAt(i), JTable.class)) {
                            tableCount++;
                            check(!table.getTableHeader().getReorderingAllowed(), "Table columns can be moved");
                            check(!table.getTableHeader().getResizingAllowed(), "Table columns can be resized");
                            check(table.getAutoResizeMode() == JTable.AUTO_RESIZE_OFF, "Wide tables need scrolling");
                            JScrollPane scroll = (JScrollPane) SwingUtilities.getAncestorOfClass(JScrollPane.class, table);
                            Rectangle viewport = SwingUtilities.convertRectangle(scroll, scroll.getViewport().getBounds(), dashboard);
                            check(viewport.x >= 0 && viewport.x + viewport.width <= dashboard.getContentPane().getWidth(),
                                    "Table viewport extends outside dashboard for " + account[0] + ": " + viewport);
                            JScrollBar bar = scroll.getHorizontalScrollBar();
                            for (int position : new int[]{bar.getMinimum(), bar.getMaximum() / 2, bar.getMaximum()}) {
                                bar.setValue(position);
                                for (int column = 0; column < table.getColumnCount(); column++) {
                                    Point cell = SwingUtilities.convertPoint(table, table.getCellRect(0, column, true).getLocation(), scroll);
                                    Point header = SwingUtilities.convertPoint(table.getTableHeader(),
                                            table.getTableHeader().getHeaderRect(column).getLocation(), scroll);
                                    check(cell.x == header.x, "Header and cell are misaligned by "
                                            + (header.x - cell.x) + "px for " + account[0] + " tab " + tabs.getTitleAt(i));
                                }
                            }
                            Rectangle last = table.getCellRect(0, table.getColumnCount() - 1, true);
                            int right = scroll.getViewport().getViewPosition().x + scroll.getViewport().getExtentSize().width;
                            check(last.x + last.width <= right,
                                    "Last column extends beyond the viewport for " + account[0] + " tab " + tabs.getTitleAt(i));
                        }
                    }
                } finally {
                    dashboard.dispose();
                }
            }
            check(tableCount >= 19, "Expected to check tables across all roles");
            System.out.println("Dashboard layout checks passed for all six roles (" + tableCount + " tables).");
        });
    }

    private static <T extends Component> List<T> find(Component root, Class<T> type) {
        List<T> results = new ArrayList<>();
        if (type.isInstance(root)) results.add(type.cast(root));
        if (root instanceof Container container) {
            for (Component child : container.getComponents()) results.addAll(find(child, type));
        }
        return results;
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
