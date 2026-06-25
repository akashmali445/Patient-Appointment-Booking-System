import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

/**
 * AdminUI.java
 * Dashboard shown when a user with role = 'admin' logs in.
 * Tabs:
 *   1. Manage Doctors   – add / delete doctors
 *   2. All Appointments – view & cancel any patient's appointment
 *   3. Manage Users     – view all users, change role, delete account
 */
public class AdminUI extends JFrame {

    private static final Color TEAL       = new Color(0, 105, 92);
    private static final Color TEAL_LIGHT = new Color(224, 242, 241);
    private static final Color RED_BTN    = new Color(198, 40, 40);
    private static final Color GREEN_OK   = new Color(0, 140, 0);

    private final User admin;

    public AdminUI(User admin) {
        this.admin = admin;
        setTitle("Admin Panel – " + admin.username);
        setSize(820, 560);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        buildUI();
    }

    // =========================================================
    //  FRAME SKELETON
    // =========================================================
    private void buildUI() {

        // ── Top bar ──────────────────────────────────────────
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(TEAL);
        topBar.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        JLabel left = new JLabel("🛡️  Admin: " + admin.username);
        left.setForeground(Color.WHITE);
        left.setFont(new Font("Arial", Font.BOLD, 14));

        JLabel centre = new JLabel("🏥  Patient Appointment – Admin Panel", SwingConstants.CENTER);
        centre.setForeground(Color.WHITE);
        centre.setFont(new Font("Arial", Font.BOLD, 15));

        JButton btnLogout = new JButton("Logout");
        btnLogout.addActionListener(e -> { dispose(); new LoginUI().setVisible(true); });

        topBar.add(left,      BorderLayout.WEST);
        topBar.add(centre,    BorderLayout.CENTER);
        topBar.add(btnLogout, BorderLayout.EAST);

        // ── Tabbed pane ──────────────────────────────────────
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Arial", Font.BOLD, 13));
        tabs.addTab("👨‍⚕️  Manage Doctors",    buildDoctorsTab());
        tabs.addTab("📋  All Appointments",   buildAllApptsTab());
        tabs.addTab("👥  Manage Users",        buildUsersTab());

        // Refresh tables when tab becomes visible
        tabs.addChangeListener(e -> {
            switch (tabs.getSelectedIndex()) {
                case 0 -> refreshDoctorsTable();
                case 1 -> refreshAllAppts();
                case 2 -> refreshUsersTable();
            }
        });

        setLayout(new BorderLayout());
        add(topBar, BorderLayout.NORTH);
        add(tabs,   BorderLayout.CENTER);
    }

    // =========================================================
    //  TAB 1 – MANAGE DOCTORS
    // =========================================================
    private DefaultTableModel doctorsModel;

    private JPanel buildDoctorsTab() {
        JPanel p = new JPanel(new BorderLayout(6, 6));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        p.setBackground(Color.WHITE);

        // ── Table ────────────────────────────────────────────
        String[] cols = {"ID", "Name", "Specialty"};
        doctorsModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(doctorsModel);
        styleTable(table);
        refreshDoctorsTable();

        // ── Add Doctor form (right side) ──────────────────────
        JPanel addForm = new JPanel(new GridBagLayout());
        addForm.setBackground(TEAL_LIGHT);
        addForm.setBorder(BorderFactory.createTitledBorder("Add New Doctor"));
        addForm.setPreferredSize(new Dimension(220, 0));
        GridBagConstraints g = new GridBagConstraints();
        g.insets  = new Insets(8, 10, 8, 10);
        g.fill    = GridBagConstraints.HORIZONTAL;
        g.weightx = 1;

        JTextField txtName = new JTextField();
        JTextField txtSpec = new JTextField();
        JLabel     lblMsg  = new JLabel(" ");
        lblMsg.setFont(new Font("Arial", Font.ITALIC, 11));

        g.gridx = 0; g.gridy = 0; addForm.add(new JLabel("Full Name:"), g);
        g.gridy = 1; addForm.add(txtName, g);
        g.gridy = 2; addForm.add(new JLabel("Specialty:"), g);
        g.gridy = 3; addForm.add(txtSpec, g);
        g.gridy = 4; addForm.add(lblMsg,  g);

        JButton btnAdd = new JButton("➕  Add Doctor");
        btnAdd.setBackground(TEAL);
        btnAdd.setForeground(Color.WHITE);
        btnAdd.setFocusPainted(false);
        btnAdd.addActionListener(e -> {
            String name = txtName.getText().trim();
            String spec = txtSpec.getText().trim();
            if (name.isEmpty() || spec.isEmpty()) {
                setMsg(lblMsg, "Both fields required.", Color.RED); return;
            }
            try {
                PreparedStatement ps = DB.get().prepareStatement(
                    "INSERT INTO doctors (name, specialty) VALUES (?, ?)");
                ps.setString(1, name);
                ps.setString(2, spec);
                ps.executeUpdate();
                setMsg(lblMsg, "✓ Doctor added.", GREEN_OK);
                txtName.setText(""); txtSpec.setText("");
                refreshDoctorsTable();
            } catch (SQLException ex) {
                setMsg(lblMsg, "Error: " + ex.getMessage(), Color.RED);
            }
        });
        g.gridy = 5; addForm.add(btnAdd, g);

        // ── South toolbar ─────────────────────────────────────
        JPanel south = toolbar();
        JButton btnDel = dangerBtn("🗑  Delete Selected Doctor");
        btnDel.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(this, "Select a doctor first."); return; }
            int id = (int) doctorsModel.getValueAt(row, 0);
            if (confirm("Delete doctor #" + id + "? This will also remove their appointments.")) {
                try {
                    // Remove appointments first (FK)
                    PreparedStatement d1 = DB.get().prepareStatement(
                        "DELETE FROM appointments WHERE doctor_id=?");
                    d1.setInt(1, id); d1.executeUpdate();
                    PreparedStatement d2 = DB.get().prepareStatement(
                        "DELETE FROM doctors WHERE id=?");
                    d2.setInt(1, id); d2.executeUpdate();
                    refreshDoctorsTable();
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
                }
            }
        });
        south.add(btnDel);

        p.add(new JScrollPane(table), BorderLayout.CENTER);
        p.add(addForm,                BorderLayout.EAST);
        p.add(south,                  BorderLayout.SOUTH);
        return p;
    }

    private void refreshDoctorsTable() {
        if (doctorsModel == null) return;
        doctorsModel.setRowCount(0);
        try {
            ResultSet rs = DB.get().createStatement()
                .executeQuery("SELECT id, name, specialty FROM doctors ORDER BY id");
            while (rs.next())
                doctorsModel.addRow(new Object[]{
                    rs.getInt("id"), rs.getString("name"), rs.getString("specialty")});
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    // =========================================================
    //  TAB 2 – ALL APPOINTMENTS
    // =========================================================
    private DefaultTableModel allApptsModel;

    private JPanel buildAllApptsTab() {
        JPanel p = new JPanel(new BorderLayout(5, 5));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        p.setBackground(Color.WHITE);

        String[] cols = {"Appt ID", "Patient", "Doctor", "Specialty", "Date", "Day", "Time"};
        allApptsModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(allApptsModel);
        styleTable(table);
        refreshAllAppts();

        JPanel south = toolbar();
        JButton btnRefresh = accentBtn("🔄  Refresh");
        btnRefresh.addActionListener(e -> refreshAllAppts());

        JButton btnCancel = dangerBtn("❌  Cancel Selected");
        btnCancel.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(this, "Select a row first."); return; }
            int id = (int) allApptsModel.getValueAt(row, 0);
            if (confirm("Cancel appointment #" + id + "?")) {
                try {
                    PreparedStatement ps = DB.get().prepareStatement(
                        "DELETE FROM appointments WHERE id=?");
                    ps.setInt(1, id); ps.executeUpdate();
                    refreshAllAppts();
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
                }
            }
        });
        south.add(btnRefresh);
        south.add(btnCancel);

        p.add(new JScrollPane(table), BorderLayout.CENTER);
        p.add(south,                  BorderLayout.SOUTH);
        return p;
    }

    private void refreshAllAppts() {
        if (allApptsModel == null) return;
        allApptsModel.setRowCount(0);
        try {
            ResultSet rs = DB.get().createStatement().executeQuery(
                "SELECT a.id, u.username, d.name, d.specialty, " +
                "       a.appointment_date, a.appointment_day, a.time_slot " +
                "FROM appointments a " +
                "JOIN users    u ON a.user_id   = u.id " +
                "JOIN doctors  d ON a.doctor_id = d.id " +
                "ORDER BY a.appointment_date, a.time_slot");
            while (rs.next())
                allApptsModel.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("username"),
                    rs.getString("name"),
                    rs.getString("specialty"),
                    rs.getString("appointment_date"),
                    rs.getString("appointment_day"),
                    rs.getString("time_slot")});
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    // =========================================================
    //  TAB 3 – MANAGE USERS
    // =========================================================
    private DefaultTableModel usersModel;

    private JPanel buildUsersTab() {
        JPanel p = new JPanel(new BorderLayout(5, 5));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        p.setBackground(Color.WHITE);

        String[] cols = {"ID", "Username", "Role"};
        usersModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(usersModel);
        styleTable(table);
        refreshUsersTable();

        JPanel south = toolbar();

        // Promote / Demote
        JButton btnToggle = accentBtn("🔄  Toggle Role (admin ↔ user)");
        btnToggle.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(this, "Select a user first."); return; }
            int    id       = (int) usersModel.getValueAt(row, 0);
            String username = (String) usersModel.getValueAt(row, 1);
            String curRole  = (String) usersModel.getValueAt(row, 2);
            // Prevent demoting yourself
            if (id == admin.id) { JOptionPane.showMessageDialog(this, "You cannot change your own role."); return; }
            String newRole  = curRole.equals("admin") ? "user" : "admin";
            if (confirm("Change " + username + "'s role from '" + curRole + "' to '" + newRole + "'?")) {
                try {
                    PreparedStatement ps = DB.get().prepareStatement(
                        "UPDATE users SET role=? WHERE id=?");
                    ps.setString(1, newRole);
                    ps.setInt(2, id);
                    ps.executeUpdate();
                    refreshUsersTable();
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
                }
            }
        });

        // Delete user
        JButton btnDel = dangerBtn("🗑  Delete Selected User");
        btnDel.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(this, "Select a user first."); return; }
            int    id       = (int) usersModel.getValueAt(row, 0);
            String username = (String) usersModel.getValueAt(row, 1);
            if (id == admin.id) { JOptionPane.showMessageDialog(this, "You cannot delete your own account."); return; }
            if (confirm("Delete user '" + username + "' and ALL their appointments?")) {
                try {
                    PreparedStatement d1 = DB.get().prepareStatement(
                        "DELETE FROM appointments WHERE user_id=?");
                    d1.setInt(1, id); d1.executeUpdate();
                    PreparedStatement d2 = DB.get().prepareStatement(
                        "DELETE FROM users WHERE id=?");
                    d2.setInt(1, id); d2.executeUpdate();
                    refreshUsersTable();
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
                }
            }
        });

        south.add(btnToggle);
        south.add(btnDel);

        p.add(new JScrollPane(table), BorderLayout.CENTER);
        p.add(south,                  BorderLayout.SOUTH);
        return p;
    }

    private void refreshUsersTable() {
        if (usersModel == null) return;
        usersModel.setRowCount(0);
        try {
            ResultSet rs = DB.get().createStatement()
                .executeQuery("SELECT id, username, role FROM users ORDER BY id");
            while (rs.next())
                usersModel.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("username"),
                    rs.getString("role")});
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    // =========================================================
    //  HELPERS
    // =========================================================
    private void styleTable(JTable t) {
        t.setRowHeight(26);
        t.setFont(new Font("Arial", Font.PLAIN, 13));
        t.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        t.getTableHeader().setBackground(TEAL);
        t.getTableHeader().setForeground(Color.WHITE);
        t.setGridColor(new Color(220, 220, 220));
        t.setSelectionBackground(new Color(178, 235, 242));
        t.setShowVerticalLines(false);
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(
                    JTable tbl, Object val, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(tbl, val, sel, foc, row, col);
                if (!sel) setBackground(row % 2 == 0 ? Color.WHITE : new Color(240, 248, 248));
                setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));
                // Colour-code the Role column
                if (val != null && val.equals("admin")) setForeground(new Color(0, 105, 92));
                else setForeground(Color.BLACK);
                return this;
            }
        });
    }

    private JPanel toolbar() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        p.setBackground(TEAL_LIGHT);
        return p;
    }

    private JButton accentBtn(String text) {
        JButton b = new JButton(text);
        b.setBackground(TEAL); b.setForeground(Color.WHITE); b.setFocusPainted(false);
        return b;
    }

    private JButton dangerBtn(String text) {
        JButton b = new JButton(text);
        b.setBackground(RED_BTN); b.setForeground(Color.WHITE); b.setFocusPainted(false);
        return b;
    }

    private void setMsg(JLabel l, String text, Color c) { l.setForeground(c); l.setText(text); }

    private boolean confirm(String msg) {
        return JOptionPane.showConfirmDialog(this, msg, "Confirm",
            JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }
}
