/**
 * Doctor.java
 * Represents one row from the 'doctors' table.
 * Used in combo boxes and tables across the UI.
 */
public class Doctor {

    public int    id;
    public String name;
    public String specialty;

    public Doctor(int id, String name, String specialty) {
        this.id        = id;
        this.name      = name;
        this.specialty = specialty;
    }

    /** Displayed in JComboBox / JList. */
    @Override
    public String toString() {
        return "Dr. ID #" + id + " | " + name + " — " + specialty;
    }
}
