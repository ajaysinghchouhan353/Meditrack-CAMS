package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.interfaces.Searchable;
import com.airtribe.meditrack.constants.AppointmentStatus;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Appointment entity with cloning support (deep copy).
 * Demonstrates Cloneable interface with enum usage for status.
 * Immutable LocalDateTime is safely shared in clones.
 */
public class Appointment implements Searchable, Serializable, Cloneable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private String doctorId;
    private String patientId;
    private LocalDateTime appointmentDateTime;
    private AppointmentStatus status;  // Use enum instead of String
    private String reason;
    private String notes;
    private List<String> tags = new ArrayList<>();

    public Appointment(String id, String doctorId, String patientId, 
                      LocalDateTime appointmentDateTime, String reason) {
        this.id = id;
        this.doctorId = doctorId;
        this.patientId = patientId;
        this.appointmentDateTime = appointmentDateTime;
        this.reason = reason;
        this.status = AppointmentStatus.PENDING;
        this.notes = "";
    }

    @Override
    public String getId() {
        return id;
    }

    public String getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(String doctorId) {
        this.doctorId = doctorId;
    }

    public String getPatientId() {
        return patientId;
    }

    public void setPatientId(String patientId) {
        this.patientId = patientId;
    }

    public LocalDateTime getAppointmentDateTime() {
        return appointmentDateTime;
    }

    public void setAppointmentDateTime(LocalDateTime appointmentDateTime) {
        this.appointmentDateTime = appointmentDateTime;
    }

    public AppointmentStatus getStatus() {
        return status;
    }

    public void setStatus(AppointmentStatus status) {
        this.status = status;
    }

    /**
     * Set status from string (for backward compatibility).
     * @param statusStr the status string
     */
    public void setStatusFromString(String statusStr) {
        this.status = AppointmentStatus.fromCode(statusStr);
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public List<String> getTags() {
        return List.copyOf(tags);
    }

    public void setTags(List<String> tags) {
        this.tags = new ArrayList<>(Objects.requireNonNull(tags, "tags"));
    }

    public void addTag(String tag) {
        tags.add(Objects.requireNonNull(tag, "tag"));
    }

    /**
     * Create a shallow copy of appointment.
     * @return a shallow copy
     */
    public Appointment shallowCopy() {
        try {
            return (Appointment) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new RuntimeException("Shallow copy failed", e);
        }
    }

    /**
     * Create a deep copy of appointment.
     * LocalDateTime is immutable, so safe to share.
     * @return a deep copy of this appointment
     */
    @Override
    public Appointment clone() throws CloneNotSupportedException {
        Appointment cloned = (Appointment) super.clone();
        cloned.tags = new ArrayList<>(tags);
        return cloned;
    }

    /**
     * Deep copy using copy constructor pattern.
     * @param source the appointment to copy
     * @return a new deep-copied appointment
     */
    public static Appointment deepCopy(Appointment source) {
        Appointment copy = new Appointment(
            source.getId(),
            source.getDoctorId(),
            source.getPatientId(),
            source.getAppointmentDateTime(),
            source.getReason()
        );
        copy.status = source.getStatus();
        copy.notes = source.getNotes();
        copy.tags = new ArrayList<>(source.tags);
        return copy;
    }

    @Override
    public String toString() {
        return "Appointment{" +
                "id='" + id + '\'' +
                ", doctorId='" + doctorId + '\'' +
                ", patientId='" + patientId + '\'' +
                ", appointmentDateTime=" + appointmentDateTime +
                ", status=" + status +
                ", reason='" + reason + '\'' +
                ", notes='" + notes + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || getClass() != other.getClass()) {
            return false;
        }
        Appointment that = (Appointment) other;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(getClass(), id);
    }

    private void readObject(ObjectInputStream input) throws IOException, ClassNotFoundException {
        input.defaultReadObject();
        if (tags == null) {
            tags = new ArrayList<>();
        }
    }
}
