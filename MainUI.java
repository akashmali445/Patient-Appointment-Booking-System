import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.Locale;

/**
 * MainUI.java
 * Main screen shown after login.
 * Three nav buttons: View Doctors | Book Appointment | My Appointments
 * Uses CardLayout to swap panels inside the same window — same pattern as BusReservation.
 */
public class MainUI extends JFrame {

    private static final Color TEAL      = new Color(0, 105, 92);
    private static final Color TEAL_LIGHT = new Color(224, 242, 241);
    private static final Color GREEN_OK  = new Color(0, 140, 0);

    private final User user;

    private JPanel     cardPanel;
    private CardLayout cardLayout;

    public MainUI(User user) {
        this.user = user;
        setTitle("Patient Appointment – Welcome, " + user.username + "  [Patient]");
        setSize(750, 520);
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

        JLabel welcome = new JLabel("👤  " + user.username);
        welcome.setForeground(Color.WHITE);
        welcome.setFont(new Font("Arial", Font.BOLD, 14));
        topBar.add(welcome, BorderLayout.WEST);

        JLabel appName = new JLabel("🏥  Patient Appointment Booking", SwingConstants.CENTER);
        appName.setForeground(Color.WHITE);
        appName.setFont(new Font("Arial", Font.BOLD, 15));
        topBar.add(appName, BorderLayout.CENTER);

        JButton btnLogout = new JButton("Logout");
        btnLogout.addActionListener(e -> { dispose(); new LoginUI().setVisible(true); });
        topBar.add(btnLogout, BorderLayout.EAST);

        // ── Navigation buttons ────────────────────────────────
        JPanel nav = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        nav.setBackground(TEAL_LIGHT);

        JButton btnDoctors = new JButton("👨‍⚕️  View Doctors");
        JButton btnBook    = new JButton("📅  Book Appointment");
        JButton btnMine    = new JButton("📋  My Appointments");

        styleNavBtn(btnDoctors);
        styleNavBtn(btnBook);
        styleNavBtn(btnMine);

        btnDoctors.addActionListener(e -> showCard("doctors"));
        btnBook.addActionListener(e    -> showCard("book"));
        btnMine.addActionListener(e    -> { refreshMyAppointments(); showCard("mine"); });

        nav.add(btnDoctors);
        nav.add(btnBook);
        nav.add(btnMine);

        // ── Card panel ────────────────────────────────────────
        cardLayout = new CardLayout();
        cardPanel  = new JPanel(cardLayout);
        cardPanel.add(buildHomePanel(),        "home");
        cardPanel.add(buildDoctorsPanel(),     "doctors");
        cardPanel.add(buildBookPanel(),        "book");
        cardPanel.add(buildMyApptsPanel(),     "mine");

        // ── Assemble frame ────────────────────────────────────
        JPanel body = new JPanel(new BorderLayout());
        body.add(nav,       BorderLayout.NORTH);
        body.add(cardPanel, BorderLayout.CENTER);

        setLayout(new BorderLayout());
        add(topBar, BorderLayout.NORTH);
        add(body,   BorderLayout.CENTER);

        showCard("home");
    }

    private void showCard(String name) { cardLayout.show(cardPanel, name); }

    // =========================================================
    //  HOME PANEL
    // =========================================================
    private JPanel buildHomePanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Color.WHITE);
        JLabel lbl = new JLabel(
            "<html><center><br><br>" +
            "<span style='font-size:28px'>🏥</span><br><br>" +
            "<h2>Welcome, " + user.username + "!</h2>" +
            "<p style='color:gray'>Use the buttons above to view doctors,<br>" +
            "book an appointment, or check your bookings.</p>" +
            "</center></html>",
            SwingConstants.CENTER);
        lbl.setFont(new Font("Arial", Font.PLAIN, 14));
        p.add(lbl, BorderLayout.CENTER);
        return p;
    }

    // =========================================================
    //  VIEW DOCTORS PANEL  (mirrors View Buses)
    // =========================================================
    private JPanel buildDoctorsPanel() {
        JPanel p = new JPanel(new BorderLayout(5, 5));
        p.setBorder(BorderFactory.createTitledBorder("Available Doctors"));
        p.setBackground(Color.WHITE);

        String[] cols = {"Doctor ID", "Name", "Specialty"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        try {
            ResultSet rs = DB.get()
                .createStatement()
                .executeQuery("SELECT id, name, specialty FROM doctors ORDER BY id");
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("specialty")
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading doctors: " + e.getMessage());
        }

        JTable table = new JTable(model);
        styleTable(table);
        p.add(new JScrollPane(table), BorderLayout.CENTER);
        return p;
    }

    // =========================================================
    //  BOOK APPOINTMENT PANEL  (mirrors Book Ticket)
    // =========================================================
    private JComboBox<Doctor> cboDoctor;
    private JComboBox<String> cboTime;
    private JTextField        txtDate    = new JTextField(12);
    private JLabel            lblBookMsg = new JLabel(" ");

    private static final String[] TIME_SLOTS = {
        "09:00", "09:30", "10:00", "10:30", "11:00", "11:30",
        "12:00", "14:00", "14:30", "15:00", "15:30", "16:00", "16:30"
    };

    private JPanel buildBookPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(BorderFactory.createTitledBorder("Book an Appointment"));
        p.setBackground(Color.WHITE);

        GridBagConstraints g = new GridBagConstraints();
        g.insets  = new Insets(10, 12, 10, 12);
        g.anchor  = GridBagConstraints.WEST;
        g.fill    = GridBagConstraints.HORIZONTAL;

        // Doctor combo
        cboDoctor = new JComboBox<>();
        loadDoctorsIntoCombo();

        // Time combo
        cboTime = new JComboBox<>(TIME_SLOTS);

        // Date hint
        txtDate.setToolTipText("Format: YYYY-MM-DD");

        // Row 0 – doctor
        g.gridx = 0; g.gridy = 0; g.weightx = 0;
        p.add(new JLabel("Select Doctor:"), g);
        g.gridx = 1; g.weightx = 1;
        p.add(cboDoctor, g);

        // Row 1 – date
        g.gridx = 0; g.gridy = 1; g.weightx = 0;
        p.add(new JLabel("Appointment Date:"), g);
        g.gridx = 1; g.weightx = 1;
        JPanel datePnl = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        datePnl.setBackground(Color.WHITE);
        datePnl.add(txtDate);
        datePnl.add(Box.createHorizontalStrut(8));
        datePnl.add(new JLabel("<html><font color='gray'>(YYYY-MM-DD)</font></html>"));
        p.add(datePnl, g);

        // Row 2 – time
        g.gridx = 0; g.gridy = 2; g.weightx = 0;
        p.add(new JLabel("Time Slot:"), g);
        g.gridx = 1; g.weightx = 1;
        p.add(cboTime, g);

        // Row 3 – button
        JButton btnConfirm = new JButton("✅  Confirm Booking");
        btnConfirm.setBackground(TEAL);
        btnConfirm.setForeground(Color.WHITE);
        btnConfirm.setFocusPainted(false);
        btnConfirm.addActionListener(e -> doBooking());
        g.gridx = 0; g.gridy = 3; g.gridwidth = 2; g.weightx = 0;
        g.fill  = GridBagConstraints.NONE;
        g.anchor = GridBagConstraints.CENTER;
        p.add(btnConfirm, g);

        // Row 4 – message
        lblBookMsg.setFont(new Font("Arial", Font.BOLD, 12));
        g.gridy = 4;
        p.add(lblBookMsg, g);

        return p;
    }

    private void loadDoctorsIntoCombo() {
        if (cboDoctor == null) return;
        cboDoctor.removeAllItems();
        try {
            ResultSet rs = DB.get()
                .createStatement()
                .executeQuery("SELECT id, name, specialty FROM doctors ORDER BY id");
            while (rs.next()) {
                cboDoctor.addItem(new Doctor(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("specialty")));
            }
        } catch (SQLException e) {
            lblBookMsg.setText("Error loading doctors.");
        }
    }

    private void doBooking() {
        if (cboDoctor == null || cboDoctor.getItemCount() == 0) {
            setBookMsg("No doctors available.", Color.RED); return;
        }

        Doctor selected = (Doctor) cboDoctor.getSelectedItem();
        String dateText = txtDate.getText().trim();
        String timeSlot = (String) cboTime.getSelectedItem();

        // Validate date format
        if (dateText.isEmpty()) {
            setBookMsg("Please enter an appointment date.", Color.RED); return;
        }
        if (!dateText.matches("\\d{4}-\\d{2}-\\d{2}")) {
            setBookMsg("Date must be in YYYY-MM-DD format.", Color.RED); return;
        }

        // Determine day of week
        LocalDate date;
        try {
            date = LocalDate.parse(dateText);
        } catch (Exception ex) {
            setBookMsg("Invalid date. Use YYYY-MM-DD.", Color.RED); return;
        }
        String dayName = date.getDayOfWeek()
            .getDisplayName(TextStyle.FULL, Locale.ENGLISH);  // e.g. "Monday"

        try {
            // Check if slot already taken
            PreparedStatement check = DB.get().prepareStatement(
                "SELECT id FROM appointments " +
                "WHERE doctor_id=? AND appointment_date=? AND time_slot=?");
            check.setInt(1, selected.id);
            check.setString(2, dateText);
            check.setString(3, timeSlot);
            if (check.executeQuery().next()) {
                setBookMsg("⚠ That slot is already booked. Choose another time.", Color.RED);
                return;
            }

            // Insert appointment
            PreparedStatement ps = DB.get().prepareStatement(
                "INSERT INTO appointments " +
                "(user_id, doctor_id, appointment_date, appointment_day, time_slot) " +
                "VALUES (?, ?, ?, ?, ?)");
            ps.setInt(1, user.id);
            ps.setInt(2, selected.id);
            ps.setString(3, dateText);
            ps.setString(4, dayName);
            ps.setString(5, timeSlot);
            ps.executeUpdate();

            setBookMsg("✅ Booked! " + selected.name + " | " +
                dayName + " " + dateText + " @ " + timeSlot, GREEN_OK);
            txtDate.setText("");

        } catch (SQLException e) {
            setBookMsg("Booking failed: " + e.getMessage(), Color.RED);
        }
    }

    private void setBookMsg(String text, Color color) {
        lblBookMsg.setForeground(color);
        lblBookMsg.setText(text);
    }

    // =========================================================
    //  MY APPOINTMENTS PANEL  (mirrors My Bookings)
    // =========================================================
    private DefaultTableModel myApptsModel;

    private JPanel buildMyApptsPanel() {
        JPanel p = new JPanel(new BorderLayout(5, 5));
        p.setBorder(BorderFactory.createTitledBorder("My Appointments"));
        p.setBackground(Color.WHITE);

        String[] cols = {"Appt ID", "Doctor", "Specialty", "Date", "Day", "Time"};
        myApptsModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable table = new JTable(myApptsModel);
        styleTable(table);
        p.add(new JScrollPane(table), BorderLayout.CENTER);

        // South toolbar: Refresh + Cancel
        JPanel south = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        south.setBackground(TEAL_LIGHT);

        JButton btnRefresh = new JButton("🔄  Refresh");
        btnRefresh.addActionListener(e -> refreshMyAppointments());

        JButton btnCancel = new JButton("❌  Cancel Selected");
        btnCancel.setForeground(Color.RED);
        btnCancel.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(this, "Select an appointment first."); return; }
            int apptId = (int) myApptsModel.getValueAt(row, 0);
            int confirm = JOptionPane.showConfirmDialog(this,
                "Cancel appointment #" + apptId + "?", "Confirm Cancellation",
                JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                cancelAppointment(apptId);
                refreshMyAppointments();
            }
        });

        south.add(btnRefresh);
        south.add(btnCancel);
        p.add(south, BorderLayout.SOUTH);

        return p;
    }

    private void refreshMyAppointments() {
        if (myApptsModel == null) return;
        myApptsModel.setRowCount(0);

        try {
            PreparedStatement ps = DB.get().prepareStatement(
                "SELECT a.id, d.name, d.specialty, " +
                "       a.appointment_date, a.appointment_day, a.time_slot " +
                "FROM appointments a " +
                "JOIN doctors d ON a.doctor_id = d.id " +
                "WHERE a.user_id = ? " +
                "ORDER BY a.appointment_date, a.time_slot");
            ps.setInt(1, user.id);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                myApptsModel.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("specialty"),
                    rs.getString("appointment_date"),
                    rs.getString("appointment_day"),
                    rs.getString("time_slot")
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading appointments: " + e.getMessage());
        }
    }

    private void cancelAppointment(int apptId) {
        try {
            PreparedStatement ps = DB.get().prepareStatement(
                "DELETE FROM appointments WHERE id=? AND user_id=?");
            ps.setInt(1, apptId);
            ps.setInt(2, user.id);
            ps.executeUpdate();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Cancel failed: " + e.getMessage());
        }
    }

    // =========================================================
    //  HELPERS
    // =========================================================
    private void styleNavBtn(JButton btn) {
        btn.setFont(new Font("Arial", Font.BOLD, 13));
        btn.setPreferredSize(new Dimension(185, 36));
        btn.setFocusPainted(false);
    }

    private void styleTable(JTable table) {
        table.setRowHeight(26);
        table.setFont(new Font("Arial", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        table.getTableHeader().setBackground(TEAL);
        table.getTableHeader().setForeground(Color.WHITE);
        table.setGridColor(new Color(220, 220, 220));
        table.setSelectionBackground(new Color(178, 235, 242));
        table.setShowVerticalLines(false);

        // Stripe rows
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable t, Object val, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                if (!sel) setBackground(row % 2 == 0 ? Color.WHITE : new Color(240, 248, 248));
                setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));
                return this;
            }
        });
    }
}
