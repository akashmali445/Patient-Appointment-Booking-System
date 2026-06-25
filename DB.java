import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * DB.java
 * Manages a single MySQL database connection for the entire app.
 * Call DB.get() anywhere you need to run a query.
 */
public class DB {

    // ✏️ Change PASS to match your MySQL setup
    private static final String URL  = "jdbc:mysql://localhost:3306/patient_appointment";
    private static final String USER = "root";
    private static final String PASS = "Mysql@2035";

    private static Connection conn = null;

    /** Returns an open connection (creates one if needed). */
    public static Connection get() {
        try {
            if (conn == null || conn.isClosed()) {
                Class.forName("com.mysql.cj.jdbc.Driver");
                conn = DriverManager.getConnection(URL, USER, PASS);
                System.out.println("DB connected.");
            }
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL driver not found. Add mysql-connector-j.jar to classpath.");
        } catch (SQLException e) {
            System.err.println("DB connection failed: " + e.getMessage());
        }
        return conn;
    }
}
