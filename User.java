/**
 * User.java
 * Holds the logged-in user's info including their role.
 * Passed from LoginUI → MainUI (user) or AdminUI (admin).
 */
public class User {

    public int    id;
    public String username;
    public String role;   // "admin" or "user"

    public User(int id, String username, String role) {
        this.id       = id;
        this.username = username;
        this.role     = role;
    }

    public boolean isAdmin() { return "admin".equalsIgnoreCase(role); }
}
