package sdams.view;

import sdams.model.User;
import sdams.repository.DataStore;
import sdams.service.AuthenticationService;
import sdams.util.StyleUtil;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

@SuppressWarnings("serial")
public final class LoginFrame extends JFrame {
    private final DataStore store;
    private final AuthenticationService authentication;
    private final JTextField username = new JTextField(22);
    private final JPasswordField password = new JPasswordField(22);
    private final JLabel message = new JLabel(" ");
    private final JCheckBox showPassword = new JCheckBox("Show password");

    public LoginFrame(DataStore store) {
        super("SDAMS - Login");
        this.store = store;
        this.authentication = new AuthenticationService(store);
        build();
    }

    private void build() {
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBorder(new EmptyBorder(25, 30, 25, 30));
        root.setBackground(StyleUtil.LIGHT);
        JLabel title = StyleUtil.heading("Self Defence Academy Management System");
        title.setHorizontalAlignment(SwingConstants.CENTER);
        root.add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 8, 8, 8);
        c.anchor = GridBagConstraints.WEST;
        c.gridx = 0; c.gridy = 0; form.add(new JLabel("Username"), c);
        c.gridx = 1; form.add(username, c);
        c.gridx = 0; c.gridy++; form.add(new JLabel("Password"), c);
        c.gridx = 1; form.add(password, c);
        c.gridx = 1; c.gridy++; form.add(showPassword, c);
        c.gridx = 1; c.gridy++; message.setForeground(StyleUtil.RED); form.add(message, c);
        root.add(form, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        JButton login = new JButton("Login"), clear = new JButton("Clear"), exit = new JButton("Exit");
        StyleUtil.styleButton(login, StyleUtil.BLUE);
        StyleUtil.styleButton(clear, Color.GRAY);
        StyleUtil.styleButton(exit, StyleUtil.RED);
        actions.add(login); actions.add(clear); actions.add(exit);
        root.add(actions, BorderLayout.SOUTH);
        setContentPane(root);

        login.addActionListener(e -> login());
        password.addActionListener(e -> login());
        showPassword.addActionListener(e -> password.setEchoChar(showPassword.isSelected() ? (char) 0 : '\u2022'));
        clear.addActionListener(e -> {
            username.setText(""); password.setText(""); showPassword.setSelected(false);
            password.setEchoChar('\u2022'); message.setText(" "); username.requestFocusInWindow();
        });
        exit.addActionListener(e -> {
            if (JOptionPane.showConfirmDialog(this, "Exit SDAMS?", "Confirm exit",
                    JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) dispose();
        });
        getRootPane().setDefaultButton(login);
        pack();
        setMinimumSize(new Dimension(560, 300));
        setLocationRelativeTo(null);
    }

    private void login() {
        String name = username.getText().trim();
        String secret = new String(password.getPassword());
        if (name.isEmpty() || secret.isEmpty()) {
            message.setText("Enter both username and password.");
            return;
        }
        try {
            User user = authentication.authenticate(name, secret).orElse(null);
            if (user == null) {
                message.setText("Invalid credentials or inactive account.");
                return;
            }
            DashboardFrame dashboard = DashboardFrame.forUser(user, store, () -> {
                new LoginFrame(store).setVisible(true);
            });
            JOptionPane.showMessageDialog(this,
                    "Login successful.\nUsername: " + user.getUsername()
                            + "\nUser ID: " + user.getId() + "\nRole: " + user.getRoleName(),
                    "Login successful", JOptionPane.INFORMATION_MESSAGE);
            dashboard.setVisible(true);
            dispose();
        } catch (RuntimeException ex) {
            message.setText("Unable to sign in. Please check the data files.");
            System.err.println("Login failed: " + ex.getMessage());
        }
    }
}
