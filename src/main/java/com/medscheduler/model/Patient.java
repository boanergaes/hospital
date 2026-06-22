package com.medscheduler.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Patient extends Person implements Serializable {

    private static final long serialVersionUID = 1L;

    private String patientId;
    private String gender;
    private String emergencyContact;
    private final List<String> medicalHistory;
    private final List<VitalSigns> vitalSignsHistory;

    public Patient() {
        this.medicalHistory = new ArrayList<>();
        this.vitalSignsHistory = new ArrayList<>();
    }

    public Patient(String firstName, String lastName, LocalDate dateOfBirth, String patientId) {
        super(firstName, lastName, dateOfBirth);
        this.patientId = patientId;
        this.medicalHistory = new ArrayList<>();
        this.vitalSignsHistory = new ArrayList<>();
    }

    @Override
    public String getRoleDescription() {
        return "Patient";
    }

    public String getPatientId() {
        return patientId;
    }

    public void setPatientId(String patientId) {
        this.patientId = patientId;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getEmergencyContact() {
        return emergencyContact;
    }

    public void setEmergencyContact(String emergencyContact) {
        this.emergencyContact = emergencyContact;
    }

    public List<String> getMedicalHistory() {
        return Collections.unmodifiableList(medicalHistory);
    }

    public void addMedicalHistoryEntry(String entry) {
        if (entry != null && !entry.isBlank()) {
            medicalHistory.add(entry.trim());
        }
    }

    public void removeMedicalHistoryEntry(int index) {
        if (index >= 0 && index < medicalHistory.size()) {
            medicalHistory.remove(index);
        }
    }

    public List<VitalSigns> getVitalSignsHistory() {
        return Collections.unmodifiableList(vitalSignsHistory);
    }

    public void addVitalSigns(VitalSigns vitalSigns) {
        if (vitalSigns != null) {
            vitalSignsHistory.add(vitalSigns);
        }
    }

    public VitalSigns getLatestVitalSigns() {
        if (vitalSignsHistory.isEmpty()) {
            return null;
        }
        return vitalSignsHistory.getLast();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Patient patient)) {
            return false;
        }
        if (patientId != null && patient.patientId != null) {
            return patientId.equalsIgnoreCase(patient.patientId);
        }
        return super.equals(o);
    }

    @Override
    public int hashCode() {
        return patientId != null ? Objects.hash(patientId.toLowerCase()) : super.hashCode();
    }

    @Override
    public String toString() {
        return getFullName() + " [" + patientId + "]";
    }
}
