package sdams.view;

import sdams.repository.DataStore;
import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

public final class LoginSuccessTest {
    private LoginSuccessTest() { }

    public static void main(String[] args) throws Exception {
        DataStore store = new DataStore();
        String[][] accounts = {
                {"manager", "1", "USR001", "Manager"},
                {"admin", "2", "USR002", "Administrator"},
                {"instructor", "3", "USR003", "Instructor"},
                {"student", "4", "USR005", "Student"},
                {"facilities", "5", "USR010", "Facilities Officer"},
                {"attendance", "6", "USR011", "Attendance Officer"}
        };
        SwingUtilities.invokeAndWait(() -> {
            for (String[] account : accounts) verifyLogin(store, account);
        });
        System.out.println("Login confirmation checks passed for all six roles.");
    }

    private static void verifyLogin(DataStore store, String[] account) {
        LoginFrame login = new LoginFrame(store);
        login.setVisible(true);
        try {
            JTextField username = find(login, JTextField.class).stream()
                    .filter(field -> !(field instanceof JPasswordField)).findFirst().orElseThrow();
            JPasswordField password = find(login, JPasswordField.class).get(0);
            JButton button = find(login, JButton.class).stream()
                    .filter(b -> b.getText().equals("Login")).findFirst().orElseThrow();
            username.setText(account[0]);
            password.setText("incorrect");
            button.doClick();
            check(login.isShowing(), "Invalid login closed the login window");
            check(find(login, JLabel.class).stream().anyMatch(label ->
                    "Invalid credentials or inactive account.".equals(label.getText())),
                    "Invalid login did not show an error");
            check(dialog() == null, "Invalid login displayed a dialog");

            password.setText(account[1]);
            AtomicReference<Throwable> failure = new AtomicReference<>();
            boolean[] shown = {false};
            Timer timer = new Timer(50, event -> {
                JDialog dialog = dialog();
                if (dialog == null) return;
                ((Timer) event.getSource()).stop();
                try {
                    check("Login successful".equals(dialog.getTitle()), "Incorrect dialog title");
                    JOptionPane pane = find(dialog, JOptionPane.class).get(0);
                    String text = String.valueOf(pane.getMessage());
                    check(text.contains("Username: " + account[0]), "Incorrect username");
                    check(text.contains("User ID: " + account[2]), "Incorrect user ID");
                    check(text.contains("Role: " + account[3]), "Incorrect role");
                    shown[0] = true;
                } catch (Throwable ex) {
                    failure.set(ex);
                } finally {
                    dialog.dispose();
                }
            });
            timer.start();
            try {
                button.doClick();
            } finally {
                timer.stop();
            }
            if (failure.get() != null) throw new AssertionError("Login dialog failed", failure.get());
            check(shown[0], "Success dialog was not shown");
            check(!login.isDisplayable(), "Login window did not close");
            check(findDashboard(account[3] + " Dashboard") != null, "Dashboard did not open");
        } finally {
            for (Window window : Window.getWindows()) window.dispose();
        }
    }

    private static JDialog dialog() {
        for (Window window : Window.getWindows())
            if (window instanceof JDialog dialog && dialog.isShowing()) return dialog;
        return null;
    }

    private static DashboardFrame findDashboard(String title) {
        for (Window window : Window.getWindows())
            if (window instanceof DashboardFrame dashboard && dashboard.isShowing()
                    && dashboard.getTitle().equals(title)) return dashboard;
        return null;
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
