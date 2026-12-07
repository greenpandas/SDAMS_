package sdams.view;

import sdams.repository.DataStore;
import sdams.service.AuthenticationService;
import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

public final class LogoutTest {
    private LogoutTest() { }

    public static void main(String[] args) throws Exception {
        DataStore store = new DataStore();
        AuthenticationService auth = new AuthenticationService(store);
        String[][] accounts = {
                {"manager", "1", "Manager"}, {"admin", "2", "Administrator"},
                {"instructor", "3", "Instructor"}, {"student", "4", "Student"},
                {"facilities", "5", "Facilities Officer"}, {"attendance", "6", "Attendance Officer"}
        };
        SwingUtilities.invokeAndWait(() -> {
            for (String[] account : accounts) verifyLogout(store, auth, account);
        });
        System.out.println("Logout checks passed for all six roles.");
    }

    private static void verifyLogout(DataStore store, AuthenticationService auth, String[] account) {
        boolean[] callback = {false};
        DashboardFrame dashboard = DashboardFrame.forUser(auth.authenticate(account[0], account[1]).orElseThrow(),
                store, () -> {
                    callback[0] = true;
                    new LoginFrame(store).setVisible(true);
                });
        dashboard.setVisible(true);
        try {
            JButton logout = find(dashboard, JButton.class).stream()
                    .filter(button -> "Logout".equals(button.getText())).findFirst().orElseThrow();
            AtomicReference<Throwable> failure = new AtomicReference<>();
            int[] step = {0};
            Timer timer = new Timer(50, event -> {
                JDialog dialog = visibleDialog();
                if (dialog == null) return;
                try {
                    JOptionPane pane = find(dialog, JOptionPane.class).get(0);
                    if (step[0] == 0) {
                        check("Confirm logout".equals(dialog.getTitle()), "Missing cancellation confirmation");
                        step[0]++;
                        pane.setValue(JOptionPane.NO_OPTION);
                    } else if (step[0] == 1) {
                        check("Confirm logout".equals(dialog.getTitle()), "Missing logout confirmation");
                        step[0]++;
                        pane.setValue(JOptionPane.YES_OPTION);
                    } else if (step[0] == 2) {
                        check("Logout successful".equals(dialog.getTitle()), "Missing success dialog");
                        check(("You have logged out of the " + account[2] + " dashboard.").equals(pane.getMessage()),
                                "Incorrect role in logout message");
                        check(dashboard.isShowing() && !callback[0], "Dashboard closed before success message");
                        step[0]++;
                        pane.setValue(JOptionPane.OK_OPTION);
                    } else {
                        throw new AssertionError("Unexpected logout dialog");
                    }
                } catch (Throwable ex) {
                    failure.set(ex);
                    ((Timer) event.getSource()).stop();
                    dialog.dispose();
                }
            });
            timer.start();
            try {
                logout.doClick();
                check(failure.get() == null, "Cancellation dialog failed: " + failure.get());
                check(step[0] == 1 && dashboard.isShowing() && !callback[0],
                        "Cancelling logout must keep the dashboard open");
                logout.doClick();
            } finally {
                timer.stop();
            }
            if (failure.get() != null) throw new AssertionError("Logout dialog failed", failure.get());
            check(step[0] == 3 && callback[0] && !dashboard.isDisplayable(), "Logout did not finish");
            check(findLogin() != null, "Login window did not reopen");
        } finally {
            for (Window window : Window.getWindows()) window.dispose();
        }
    }

    private static JDialog visibleDialog() {
        for (Window window : Window.getWindows())
            if (window instanceof JDialog dialog && dialog.isShowing()) return dialog;
        return null;
    }

    private static LoginFrame findLogin() {
        for (Window window : Window.getWindows())
            if (window instanceof LoginFrame login && login.isShowing()) return login;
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
