/**
 * Appointment.java
 * Represents one row from the 'appointments' table.
 * Used when displaying the patient's appointment history.
 */
public class Appointment {

    public int    id;
    public int    doctorId;
    public String appointmentDate; // e.g. "2025-06-15"
    public String appointmentDay;  // e.g. "Sunday"
    public String timeSlot;        // e.g. "10:00"

    public Appointment(int id, int doctorId,
                       String appointmentDate,
                       String appointmentDay,
                       String timeSlot) {
        this.id              = id;
        this.doctorId        = doctorId;
        this.appointmentDate = appointmentDate;
        this.appointmentDay  = appointmentDay;
        this.timeSlot        = timeSlot;
    }
}
