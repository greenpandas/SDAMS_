package sdams.util;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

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
}
