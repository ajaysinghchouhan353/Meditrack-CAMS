package com.airtribe.meditrack.entity;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Patient entity with cloning support (deep copy).
 * Demonstrates Cloneable interface with proper deep copy implementation.
 * Medical history and other nested data are properly cloned.
 */
public class Patient extends Person implements Cloneable {
    private static final long serialVersionUID = 1L;

    private LocalDate dateOfBirth;
    private String gender;
    private String bloodGroup;
    private String medicalHistory;
    private List<String> medicalHistoryEntries = new ArrayList<>();

    public Patient(String id, String name, String email, String phoneNumber, String address,
                   LocalDate dateOfBirth, String gender, String bloodGroup) {
        super(id, name, email, phoneNumber, address);
        this.dateOfBirth = dateOfBirth;
        this.gender = gender;
        this.bloodGroup = bloodGroup;
        this.medicalHistory = "";
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getBloodGroup() {
        return bloodGroup;
    }

    public void setBloodGroup(String bloodGroup) {
        this.bloodGroup = bloodGroup;
    }

    public String getMedicalHistory() {
        return medicalHistory;
    }

    public void setMedicalHistory(String medicalHistory) {
        this.medicalHistory = medicalHistory;
    }

    public List<String> getMedicalHistoryEntries() {
        return List.copyOf(medicalHistoryEntries);
    }

    public void setMedicalHistoryEntries(List<String> entries) {
        medicalHistoryEntries = new ArrayList<>(Objects.requireNonNull(entries, "entries"));
    }

    public void addMedicalHistoryEntry(String entry) {
        medicalHistoryEntries.add(Objects.requireNonNull(entry, "entry"));
    }

    /**
     * Create a shallow copy of patient.
     * Shares the mutable medical-history entry list with the source.
     * @return a shallow copy
     */
    public Patient shallowCopy() {
        Patient copy = new Patient(
            getId(),
            getName(),
            getEmail(),
            getPhoneNumber(),
            getAddress(),
            dateOfBirth,
            gender,
            bloodGroup
        );
        copy.medicalHistory = medicalHistory;
        copy.medicalHistoryEntries = medicalHistoryEntries;
        return copy;
    }

    /**
     * Create a deep copy of patient.
     * Copies the mutable medical-history entry list.
     * @return a deep copy of this patient
     */
    @Override
    public Patient clone() throws CloneNotSupportedException {
        Patient cloned = new Patient(
            getId(),
            getName(),
            getEmail(),
            getPhoneNumber(),
            getAddress(),
            dateOfBirth,
            gender,
            bloodGroup
        );
        cloned.medicalHistory = this.medicalHistory;
        cloned.medicalHistoryEntries = new ArrayList<>(medicalHistoryEntries);
        return cloned;
    }

    /**
     * Deep copy using copy constructor pattern.
     * Alternative to clone() method.
     * @param source the patient to copy
     * @return a new deep-copied patient
     */
    public static Patient deepCopy(Patient source) {
        Patient copy = new Patient(
            source.getId(),
            source.getName(),
            source.getEmail(),
            source.getPhoneNumber(),
            source.getAddress(),
            source.dateOfBirth,  // LocalDate is immutable, safe to share
            source.gender,
            source.bloodGroup
        );
        copy.medicalHistory = source.medicalHistory;
        copy.medicalHistoryEntries = new ArrayList<>(source.medicalHistoryEntries);
        return copy;
    }

    @Override
    public String toString() {
        return "Patient{" +
                "id='" + getId() + '\'' +
                ", name='" + getName() + '\'' +
                ", dateOfBirth=" + dateOfBirth +
                ", gender='" + gender + '\'' +
                ", bloodGroup='" + bloodGroup + '\'' +
                ", medicalHistory='" + medicalHistory + '\'' +
                '}';
    }

    private void readObject(ObjectInputStream input) throws IOException, ClassNotFoundException {
        input.defaultReadObject();
        if (medicalHistoryEntries == null) {
            medicalHistoryEntries = new ArrayList<>();
        }
    }
}
