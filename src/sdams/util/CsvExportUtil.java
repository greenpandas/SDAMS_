package sdams.util;

import javax.swing.*;
import javax.swing.table.TableModel;
import java.awt.Component;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

public final class CsvExportUtil {
    private CsvExportUtil() { }

    public static void export(Component parent, JTable table) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export visible table to CSV");
        if (chooser.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) return;
        File selected = chooser.getSelectedFile();
        File file = selected.getName().toLowerCase().endsWith(".csv")
                ? selected : new File(selected.getParentFile(), selected.getName() + ".csv");
        try (BufferedWriter writer = Files.newBufferedWriter(file.toPath(), StandardCharsets.UTF_8)) {
            TableModel model = table.getModel();
            for (int c = 0; c < model.getColumnCount(); c++) {
                if (c > 0) writer.write(',');
                writer.write(quote(model.getColumnName(c)));
            }
            writer.newLine();
            for (int r = 0; r < table.getRowCount(); r++) {
                for (int c = 0; c < table.getColumnCount(); c++) {
                    if (c > 0) writer.write(',');
                    writer.write(quote(String.valueOf(table.getValueAt(r, c))));
                }
                writer.newLine();
            }
            JOptionPane.showMessageDialog(parent, "CSV exported successfully:\n" + file.getAbsolutePath());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(parent, "The CSV file could not be saved.", "Export error", JOptionPane.ERROR_MESSAGE);
            System.err.println("CSV export failed: " + ex.getMessage());
        }
    }

    private static String quote(String value) {
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}
