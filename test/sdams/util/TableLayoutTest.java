package sdams.util;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.Dimension;
import java.awt.event.ComponentEvent;
import java.awt.event.ComponentListener;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

public final class TableLayoutTest {
    private TableLayoutTest() { }

    public static void main(String[] args) throws Exception {
        AtomicReference<JTable> tableRef = new AtomicReference<>();
        AtomicReference<JScrollPane> scrollRef = new AtomicReference<>();
        SwingUtilities.invokeAndWait(() -> {
            JTable table = new JTable(new DefaultTableModel(
                    new Object[][]{{"A", "B"}}, new String[]{"ID", "Student Name"}));
            JScrollPane scroll = StyleUtil.tableScrollPane(table);
            tableRef.set(table);
            scrollRef.set(scroll);
            check(!table.getTableHeader().getReorderingAllowed(), "Columns must not be draggable");
            check(!table.getTableHeader().getResizingAllowed(), "Columns must not be manually resizable");
            check(!table.getColumnModel().getColumn(0).getResizable(), "Column resizing must be disabled");

            resizeViewport(scroll, 600);
            check(totalWidth(table) == 600, "A narrow table must fill the available viewport");
            resizeViewport(scroll, 100);
            check(totalWidth(table) >= 180, "A wide table must retain readable widths for scrolling");
            table.setValueAt("A considerably longer student name", 0, 1);
        });
        AtomicBoolean updated = new AtomicBoolean();
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(3);
        while (!updated.get() && System.nanoTime() < deadline) {
            SwingUtilities.invokeAndWait(() -> updated.set(
                    tableRef.get().getColumnModel().getColumn(1).getPreferredWidth() > 90));
            if (!updated.get()) Thread.sleep(10);
        }
        SwingUtilities.invokeAndWait(() -> {
            JTable table = tableRef.get();
            check(updated.get(), "Column widths must adapt when data changes");
            resizeViewport(scrollRef.get(), 600);
            check(totalWidth(table) == 600, "Columns must adapt when the viewport grows again");
        });
        System.out.println("Table layout checks passed.");
    }

    private static void resizeViewport(JScrollPane scroll, int width) {
        JViewport viewport = scroll.getViewport();
        viewport.setExtentSize(new Dimension(width, 300));
        ComponentEvent event = new ComponentEvent(viewport, ComponentEvent.COMPONENT_RESIZED);
        for (ComponentListener listener : viewport.getComponentListeners()) listener.componentResized(event);
    }

    private static int totalWidth(JTable table) {
        int total = 0;
        for (int i = 0; i < table.getColumnCount(); i++) {
            total += table.getColumnModel().getColumn(i).getPreferredWidth();
        }
        return total;
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
