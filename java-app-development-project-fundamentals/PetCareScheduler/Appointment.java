import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents a scheduled pet appointment.
 */
public class Appointment implements Serializable {
    private static final long serialVersionUID = 1L;

    private String type;             // e.g., Vet Visit, Vaccination, Grooming
    private LocalDateTime dateTime;  // Scheduled date and time
    private String notes;            // Optional notes

    public Appointment(String type, LocalDateTime dateTime, String notes) {
        this.type = type;
        this.dateTime = dateTime;
        this.notes = (notes == null || notes.trim().isEmpty()) ? "None" : notes.trim();
    }

    // Getters and Setters
    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public void setDateTime(LocalDateTime dateTime) {
        this.dateTime = dateTime;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        return "Type: " + type + 
               " | Date & Time: " + dateTime.format(formatter) + 
               " | Notes: " + notes;
    }
}