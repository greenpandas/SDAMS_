package sdams.view;

import sdams.repository.DataStore;
import sdams.service.AuthenticationService;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

public final class LiveDashboardTableTest {
    private LiveDashboardTableTest() { }

    public static void main(String[] args) throws Exception {
        DataStore store = new DataStore();
        AuthenticationService auth = new AuthenticationService(store);
        String[][] accounts = {
                {"manager", "Manager123"}, {"admin", "Admin123"}, {"instructor", "Instructor123"},
                {"student", "Student123"}, {"facilities", "Facilities123"}, {"attendance", "Attendance123"}
        };
        AtomicInteger tableCount = new AtomicInteger();
        for (String[] account : accounts) {
            AtomicReference<DashboardFrame> frame = new AtomicReference<>();
            AtomicReference<JTabbedPane> tabs = new AtomicReference<>();
            SwingUtilities.invokeAndWait(() -> {
                DashboardFrame dashboard = DashboardFrame.forUser(
                        auth.authenticate(account[0], account[1]).orElseThrow(), store, () -> { });
                dashboard.setVisible(true);
                frame.set(dashboard);
                tabs.set(find(dashboard, JTabbedPane.class).get(0));
            });
            try {
                int count = tabs.get().getTabCount();
                for (int index = 1; index < count; index++) {
                    int tabIndex = index;
                    SwingUtilities.invokeAndWait(() -> tabs.get().setSelectedIndex(tabIndex));
                    for (int width : new int[]{900, 1120}) {
                        SwingUtilities.invokeAndWait(() -> frame.get().setSize(width, 720));
                        Thread.sleep(100);
                        SwingUtilities.invokeAndWait(() -> {
                            List<JTable> tables = find(tabs.get().getSelectedComponent(), JTable.class);
                            if (width == 900) tableCount.addAndGet(tables.size());
                            for (JTable table : tables)
                                verify(table, account[0] + " / " + tabs.get().getTitleAt(tabIndex));
                        });
                    }
                }
            } finally {
                SwingUtilities.invokeAndWait(() -> frame.get().dispose());
            }
        }
        check(tableCount.get() >= 20, "Expected tables from all six roles");
        System.out.println("Checked " + tableCount + " live role tables at two window sizes.");
    }

    private static void verify(JTable table, String name) {
        JScrollPane scroll = (JScrollPane) SwingUtilities.getAncestorOfClass(JScrollPane.class, table);
        JScrollBar bar = scroll.getHorizontalScrollBar();
        int maximum = bar.getMaximum() - bar.getVisibleAmount();
        for (int position : new int[]{0, maximum / 2, maximum}) {
            bar.setValue(position);
            check(scroll.getViewport().getViewPosition().x == scroll.getColumnHeader().getViewPosition().x,
                    name + ": header scroll differs from body");
            for (int column = 0; column < table.getColumnCount(); column++) {
                Rectangle cell = table.getCellRect(0, column, true);
                Rectangle content = table.getCellRect(0, column, false);
                Rectangle header = table.getTableHeader().getHeaderRect(column);
                Point cellPoint = SwingUtilities.convertPoint(table, cell.getLocation(), scroll);
                Point headerPoint = SwingUtilities.convertPoint(table.getTableHeader(), header.getLocation(), scroll);
                check(cellPoint.x == headerPoint.x && cell.width == header.width, name + ": header is misaligned");
                check(content.x >= cell.x && content.x + content.width <= cell.x + cell.width,
                        name + ": cell renderer extends outside its column");
                if (column + 1 < table.getColumnCount()) {
                    Rectangle next = table.getCellRect(0, column + 1, false);
                    check(next.x - (content.x + content.width) >= 8, name + ": insufficient cell spacing");
                }
            }
        }
        Rectangle last = table.getCellRect(0, table.getColumnCount() - 1, true);
        check(last.x + last.width <= scroll.getViewport().getViewPosition().x + scroll.getViewport().getExtentSize().width,
                name + ": final column extends beyond viewport");
        if (table.getRowCount() > 0) {
            Rectangle cell = table.getCellRect(0, 0, true);
            MouseEvent event = new MouseEvent(table, MouseEvent.MOUSE_MOVED, 0, 0, cell.x + 1, cell.y + 1, 0, false);
            check(String.valueOf(table.getValueAt(0, 0)).equals(table.getToolTipText(event)), name + ": missing cell tooltip");
        }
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
