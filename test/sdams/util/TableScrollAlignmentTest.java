package sdams.util;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.util.concurrent.atomic.AtomicReference;

public final class TableScrollAlignmentTest {
    private TableScrollAlignmentTest() { }

    public static void main(String[] args) throws Exception {
        AtomicReference<JFrame> frameRef = new AtomicReference<>();
        AtomicReference<JScrollPane> scrollRef = new AtomicReference<>();
        AtomicReference<JTable> tableRef = new AtomicReference<>();
        SwingUtilities.invokeAndWait(() -> {
            DefaultTableModel model = new DefaultTableModel(
                    new Object[][]{{"USR001", "Nora Wong", "Long example description of a facility problem",
                            "IN_PROGRESS", "Officer has arranged an inspection", "Studio A"}},
                    new String[]{"User ID", "Student Name", "Description", "Status", "Officer Remarks", "Location"});
            JTable table = StyleUtil.createTable(model);
            JScrollPane scroll = StyleUtil.tableScrollPane(table);
            JFrame frame = new JFrame("Table alignment test");
            frame.add(scroll);
            frame.setSize(500, 300);
            frame.setVisible(true);
            frameRef.set(frame);
            scrollRef.set(scroll);
            tableRef.set(table);
        });
        try {
            settle();
            SwingUtilities.invokeAndWait(() -> {
                verify(scrollRef.get(), tableRef.get());
                frameRef.get().setSize(700, 300);
            });
            settle();
            SwingUtilities.invokeAndWait(() -> {
                verify(scrollRef.get(), tableRef.get());
                tableRef.get().setValueAt("An updated and considerably longer officer remark to check resizing", 0, 4);
            });
            settle();
            SwingUtilities.invokeAndWait(() -> {
                JTable table = tableRef.get();
                verify(scrollRef.get(), table);
                Rectangle cell = table.getCellRect(0, 4, true);
                MouseEvent event = new MouseEvent(table, MouseEvent.MOUSE_MOVED, 0, 0, cell.x + 1, cell.y + 1, 0, false);
                check(table.getValueAt(0, 4).equals(table.getToolTipText(event)), "Long values must remain readable");
            });
        } finally {
            SwingUtilities.invokeAndWait(() -> frameRef.get().dispose());
        }
        System.out.println("Header and cell alignment passed at multiple scroll positions and window sizes.");
    }

    private static void verify(JScrollPane scroll, JTable table) {
        JScrollBar bar = scroll.getHorizontalScrollBar();
        int max = bar.getMaximum() - bar.getVisibleAmount();
        check(max > 0, "Test table must require horizontal scrolling");
        for (int position : new int[]{0, max / 2, max}) {
            bar.setValue(position);
            check(scroll.getViewport().getViewPosition().x == position, "Body did not scroll");
            check(scroll.getColumnHeader().getViewPosition().x == position, "Header did not scroll with body");
            for (int column = 0; column < table.getColumnCount(); column++) {
                Rectangle cell = table.getCellRect(0, column, true);
                Rectangle header = table.getTableHeader().getHeaderRect(column);
                Point cellPoint = SwingUtilities.convertPoint(table, cell.getLocation(), scroll);
                Point headerPoint = SwingUtilities.convertPoint(table.getTableHeader(), header.getLocation(), scroll);
                check(cellPoint.x == headerPoint.x && cell.width == header.width,
                        "Header and body column boundaries do not match at scroll position " + position);
            }
        }
        Rectangle last = table.getCellRect(0, table.getColumnCount() - 1, true);
        int right = scroll.getViewport().getViewPosition().x + scroll.getViewport().getExtentSize().width;
        check(last.x + last.width <= right, "The last column is clipped at the right edge");
    }

    private static void settle() throws Exception {
        Thread.sleep(150);
        SwingUtilities.invokeAndWait(() -> { });
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
