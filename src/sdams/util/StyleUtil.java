package sdams.util;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumn;
import javax.swing.table.TableModel;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseEvent;

public final class StyleUtil {
    public static final Color NAVY = new Color(28, 54, 91);
    public static final Color BLUE = new Color(42, 105, 175);
    public static final Color GREEN = new Color(46, 125, 80);
    public static final Color ORANGE = new Color(195, 115, 25);
    public static final Color RED = new Color(175, 55, 55);
    public static final Color LIGHT = new Color(246, 248, 251);

    private StyleUtil() { }

    public static void styleButton(JButton button, Color background) {
        button.setBackground(background);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setFont(new Font("SansSerif", Font.BOLD, 13));
        button.setBorder(new EmptyBorder(7, 12, 7, 12));
        button.setOpaque(true);
    }

    public static JLabel heading(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.BOLD, 19));
        label.setForeground(NAVY);
        return label;
    }

    public static JPanel paddedPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(14, 16, 14, 16));
        panel.setBackground(LIGHT);
        return panel;
    }

    @SuppressWarnings("serial")
    public static JTable createTable(TableModel model) {
        return new JTable(model) {
            @Override public String getToolTipText(MouseEvent event) {
                int row = rowAtPoint(event.getPoint());
                int column = columnAtPoint(event.getPoint());
                if (row < 0 || column < 0) return null;
                Object value = getValueAt(row, column);
                return value == null ? null : value.toString();
            }
        };
    }

    public static JScrollPane tableScrollPane(JTable table) {
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        table.setFillsViewportHeight(true);
        table.setIntercellSpacing(new Dimension(8, 1));
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setResizingAllowed(false);
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setResizable(false);
        }

        JScrollPane scroll = new JScrollPane(table);
        scroll.setMinimumSize(new Dimension(0, 0));
        scroll.setBorder(BorderFactory.createCompoundBorder(
                new EmptyBorder(0, 4, 0, 4), scroll.getBorder()));
        Runnable resize = () -> {
            int columns = table.getColumnCount();
            if (columns == 0) return;
            int[] widths = new int[columns];
            int total = 0;
            for (int column = 0; column < columns; column++) {
                TableColumn tableColumn = table.getColumnModel().getColumn(column);
                TableCellRenderer headerRenderer = tableColumn.getHeaderRenderer();
                if (headerRenderer == null) headerRenderer = table.getTableHeader().getDefaultRenderer();
                int width = headerRenderer.getTableCellRendererComponent(table, tableColumn.getHeaderValue(),
                        false, false, -1, column).getPreferredSize().width + 16;
                for (int row = 0; row < Math.min(table.getRowCount(), 200); row++) {
                    Component cell = table.prepareRenderer(table.getCellRenderer(row, column), row, column);
                    width = Math.max(width, cell.getPreferredSize().width + 16);
                }
                widths[column] = Math.max(90, Math.min(240, width));
                total += widths[column];
            }
            int extra = Math.max(0, scroll.getViewport().getExtentSize().width - total);
            for (int column = 0; column < columns; column++) {
                int width = widths[column] + extra / columns + (column < extra % columns ? 1 : 0);
                table.getColumnModel().getColumn(column).setPreferredWidth(width);
            }
        };
        scroll.getViewport().addComponentListener(new ComponentAdapter() {
            @Override public void componentResized(ComponentEvent event) { resize.run(); }
        });
        Timer resizeAfterChange = new Timer(0, event -> resize.run());
        resizeAfterChange.setRepeats(false);
        table.getModel().addTableModelListener(event -> {
            if (event.getFirstRow() == javax.swing.event.TableModelEvent.HEADER_ROW) return;
            resizeAfterChange.restart();
        });
        resize.run();
        return scroll;
    }
}
