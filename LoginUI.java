import javax.swing.*;
import java.awt.*;
import java.sql.*;

/**
 * LoginUI.java
 * First screen the user sees.
 * After successful login, routes to AdminUI (role=admin) or MainUI (role=user).
 */
public class LoginUI extends JFrame {

    private JTextField     txtUsername = new JTextField(16);
    private JPasswordField txtPassword = new JPasswordField(16);
    private JLabel         lblMsg      = new JLabel(" ");

    public LoginUI() {
        setTitle("Patient Appointment – Login");
        setSize(420, 320);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        buildUI();
    }

    private void buildUI() {

        // ── Header ────────────────────────────────────────────────────────
        JPanel header = new JPanel();
        header.setBackground(new Color(0, 105, 92));
        header.setBorder(BorderFactory.createEmptyBorder(16, 0, 16, 0));
        JLabel title = new JLabel("🏥  Patient Appointment Booking");
        title.setFont(new Font("Arial", Font.BOLD, 16));
        title.setForeground(Color.WHITE);
        header.add(title);

        // ── Form ──────────────────────────────────────────────────────────
        JPanel form = new JPanel(new GridLayout(5, 2, 8, 10));
        form.setBorder(BorderFactory.createEmptyBorder(22, 45, 12, 45));

        form.add(new JLabel("Username:"));  form.add(txtUsername);
        form.add(new JLabel("Password:"));  form.add(txtPassword);

        lblMsg.setForeground(Color.RED);
        lblMsg.setFont(new Font("Arial", Font.ITALIC, 11));
        form.add(lblMsg);
        form.add(new JLabel(""));

        JButton btnLogin = new JButton("Login");
        JButton btnReg   = new JButton("Register");
        btnLogin.addActionListener(e -> doLogin());
        btnReg.addActionListener(e   -> doRegister());
        form.add(btnLogin);
        form.add(btnReg);

        // ── Role hint label ───────────────────────────────────────────────
        JLabel hint = new JLabel("Admin accounts are redirected to the Admin Panel.", SwingConstants.CENTER);
        hint.setFont(new Font("Arial", Font.ITALIC, 10));
        hint.setForeground(new Color(120, 120, 120));
        hint.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));

        txtPassword.addActionListener(e -> doLogin());

        setLayout(new BorderLayout());
        add(header, BorderLayout.NORTH);
        add(form,   BorderLayout.CENTER);
        add(hint,   BorderLayout.SOUTH);
    }

    // ── Login ─────────────────────────────────────────────────────────────
    private void doLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            lblMsg.setText("Please enter username and password."); return;
        }

        try {
            PreparedStatement ps = DB.get().prepareStatement(
                "SELECT id, username, role FROM users WHERE username=? AND password=?");
            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                User user = new User(
                    rs.getInt("id"),
                    rs.getString("username"),
                    rs.getString("role"));
                dispose();
                // Route by role
                if (user.isAdmin()) {
                    new AdminUI(user).setVisible(true);
                } else {
                    new MainUI(user).setVisible(true);
                }
            } else {
                lblMsg.setText("Invalid username or password.");
                txtPassword.setText("");
            }
        } catch (SQLException e) {
            lblMsg.setText("DB error: " + e.getMessage());
        }
    }

    // ── Register (always creates role = 'user') ───────────────────────────
    private void doRegister() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            lblMsg.setText("Enter a username and password to register."); return;
        }

        try {
            PreparedStatement check = DB.get().prepareStatement(
                "SELECT id FROM users WHERE username=?");
            check.setString(1, username);
            if (check.executeQuery().next()) {
                lblMsg.setText("Username already exists. Try another."); return;
            }

            PreparedStatement ins = DB.get().prepareStatement(
                "INSERT INTO users (username, password, role) VALUES (?, ?, 'user')");
            ins.setString(1, username);
            ins.setString(2, password);
            ins.executeUpdate();

            lblMsg.setForeground(new Color(0, 140, 0));
            lblMsg.setText("Registered as Patient! You can now log in.");
        } catch (SQLException e) {
            lblMsg.setText("DB error: " + e.getMessage());
        }
    }
}
