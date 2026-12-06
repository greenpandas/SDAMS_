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
                    JPanel overview = (JPanel) tabs.getComponentAt(0);
                    JPanel cards = (JPanel) ((BorderLayout) overview.getLayout()).getLayoutComponent(BorderLayout.CENTER);
                    check(cards.getComponentCount() >= 4, "Missing overview cards for " + account[0]);
                    for (Component card : cards.getComponents()) {
                        check(card.getWidth() == 220 && card.getHeight() == 95,
                                "Overview cards must remain compact for " + account[0]);
                    }
                    for (int[] size : new int[][]{{900, 600}, {1120, 720}}) {
                        dashboard.setSize(size[0], size[1]);
                        dashboard.validate();
                        JPanel help = (JPanel) ((BorderLayout) overview.getLayout()).getLayoutComponent(BorderLayout.SOUTH);
                        List<JButton> shortcuts = find(help, JButton.class);
                        check(shortcuts.size() == 3, "Missing quick actions for " + account[0]);
                        check(find(help, JLabel.class).stream().anyMatch(label -> label.getText().equals("Your workflow")),
                                "Missing workflow guidance for " + account[0]);
                        for (JLabel label : find(help, JLabel.class))
                            check(label.getFontMetrics(label.getFont()).stringWidth(label.getText()) <= label.getWidth(),
                                    "Overview guidance clipped for " + account[0] + ": " + label.getText());
                        for (Component card : cards.getComponents())
                            check(card.getY() + card.getHeight() <= cards.getHeight(),
                                    "Overview cards clipped for " + account[0]);
                        for (JButton shortcut : shortcuts) {
                            check(shortcut.getFontMetrics(shortcut.getFont()).stringWidth(shortcut.getText())
                                            + shortcut.getInsets().left + shortcut.getInsets().right <= shortcut.getWidth(),
                                    "Quick action text clipped for " + account[0] + ": " + shortcut.getText());
                            Rectangle bounds = SwingUtilities.convertRectangle(shortcut.getParent(), shortcut.getBounds(), overview);
                            check(bounds.x >= 0 && bounds.y >= 0 && bounds.x + bounds.width <= overview.getWidth()
                                            && bounds.y + bounds.height <= overview.getHeight(),
                                    "Quick action clipped for " + account[0] + ": " + shortcut.getText());
                            shortcut.doClick();
                            check(tabs.getTitleAt(tabs.getSelectedIndex()).equals(shortcut.getText()),
                                    "Quick action opened the wrong tab for " + account[0]);
                            tabs.setSelectedIndex(0);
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
            check(tableCount >= 20, "Expected to check tables across all roles");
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
