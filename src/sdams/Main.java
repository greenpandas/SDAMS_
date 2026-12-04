package sdams;

import sdams.repository.DataStore;
import sdams.view.LoginFrame;
import javax.swing.SwingUtilities;

public final class Main {
    private Main() { }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame(new DataStore()).setVisible(true));
    }
}
