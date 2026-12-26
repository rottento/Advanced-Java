
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class LibraryManagementSystem extends JFrame implements ActionListener {

    JTextField usernameField;
    JPasswordField passwordField;
    JButton loginButton, clearButton;

    public LibraryManagementSystem() {

        setTitle("Library Management System");
        setSize(450, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(5, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        panel.add(new JLabel("Library Management System"));
        panel.add(new JLabel("Login"));

        panel.add(new JLabel("Username:"));
        usernameField = new JTextField();
        panel.add(usernameField);

        panel.add(new JLabel("Password:"));
        passwordField = new JPasswordField();
        panel.add(passwordField);

        loginButton = new JButton("Login");
        clearButton = new JButton("Clear");

        loginButton.addActionListener(this);
        clearButton.addActionListener(this);

        panel.add(loginButton);
        panel.add(clearButton);

        add(panel);

        createFirstAdminIfNeeded();

        setVisible(true);
    }

    private void createFirstAdminIfNeeded() {

        String sql = "SELECT user_id FROM users WHERE role = 'ADMIN' LIMIT 1";

        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (!rs.next()) {

                JTextField username = new JTextField();
                JPasswordField password = new JPasswordField();

                Object[] fields = {
                        "Create first administrator account",
                        "Username:", username,
                        "Password:", password
                };

                int choice = JOptionPane.showConfirmDialog(
                        this, fields, "First Admin Setup",
                        JOptionPane.OK_CANCEL_OPTION
                );

                if (choice == JOptionPane.OK_OPTION) {

                    String newUsername = username.getText().trim();
                    String newPassword = new String(password.getPassword());

                    if (newUsername.isEmpty() || newPassword.isEmpty()) {
                        JOptionPane.showMessageDialog(this, "Fill in both fields.");
                        return;
                    }

                    String insert = "INSERT INTO users "
                            + "(username, password_hash, role) "
                            + "VALUES (?, ?, 'ADMIN')";

                    try (PreparedStatement insertPs = con.prepareStatement(insert)) {
                        insertPs.setString(1, newUsername);
                        insertPs.setString(2, newPassword);
                        insertPs.executeUpdate();
                    }

                    JOptionPane.showMessageDialog(this, "Admin account created!");
                }
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Database error: " + e.getMessage());
        }
    }

    public void actionPerformed(ActionEvent e) {

        if (e.getSource() == clearButton) {
            usernameField.setText("");
            passwordField.setText("");
        }

        if (e.getSource() == loginButton) {

            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());

            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Enter username and password.");
                return;
            }

            String sql = "SELECT role FROM users "
                    + "WHERE username = ? AND password_hash = ?";

            try (Connection con = Database.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, username);
                ps.setString(2, password);

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {
                        JOptionPane.showMessageDialog(this, "Login successful!");
                        dispose();
                        new MainApp();
                    } else {
                        JOptionPane.showMessageDialog(this,
                                "Invalid username or password.");
                    }
                }

            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this,
                        "Database error: " + ex.getMessage());
            }
        }
    }
}
