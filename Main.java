import javax.swing.*;

/**
 * Main.java
 * Entry point of the Patient Appointment Booking System.
 *
 * Roles:
 *   admin → AdminUI  (manage doctors, view all appointments, manage users)
 *   user  → MainUI   (book appointments, view own appointments)
 *
 * Compile:  javac -cp .;mysql-connector-j.jar *.java       (Windows)
 *           javac -cp .:mysql-connector-j.jar *.java        (Linux/macOS)
 * Run:      java  -cp .;mysql-connector-j.jar Main          (Windows)
 *           java  -cp .:mysql-connector-j.jar Main           (Linux/macOS)
 */
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {

            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
            catch (Exception ignored) {}

            if (DB.get() == null) {
                JOptionPane.showMessageDialog(null,
                    "Could not connect to the database.\n\n" +
                    "Please check:\n" +
                    "  1. MySQL is running\n" +
                    "  2. DB credentials in DB.java are correct\n" +
                    "  3. The 'patient_appointment' database exists (run setup.sql)\n" +
                    "  4. mysql-connector-j.jar is in the classpath",
                    "Database Error", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }

            new LoginUI().setVisible(true);
        });
    }
}
