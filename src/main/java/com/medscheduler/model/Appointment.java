package com.medscheduler.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Objects;
import java.util.UUID;

public class Appointment implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final int DEFAULT_DURATION_MINUTES = 30;

    private String appointmentId;
    private LocalDate date;
    private LocalTime time;
    private MedicalProfessional doctor;
    private Patient patient;
    private AppointmentStatus status;
    private int durationMinutes;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime lastModifiedAt;

    public Appointment() {
        this.appointmentId = UUID.randomUUID().toString();
        this.status = AppointmentStatus.SCHEDULED;
        this.durationMinutes = DEFAULT_DURATION_MINUTES;
        this.createdAt = LocalDateTime.now();
        this.lastModifiedAt = this.createdAt;
    }

    public Appointment(LocalDate date, LocalTime time, MedicalProfessional doctor, Patient patient) {
        this();
        this.date = date;
        this.time = time;
        this.doctor = doctor;
        this.patient = patient;
    }

    public LocalDateTime getEndDateTime() {
        return LocalDateTime.of(date, time).plusMinutes(durationMinutes);
    }

    public LocalDateTime getStartDateTime() {
        return LocalDateTime.of(date, time);
    }

    public boolean overlaps(Appointment other) {
        if (other == null || date == null || other.date == null || !date.equals(other.date)) {
            return false;
        }
        if (status == AppointmentStatus.CANCELLED || other.status == AppointmentStatus.CANCELLED) {
            return false;
        }
        LocalDateTime thisStart = getStartDateTime();
        LocalDateTime thisEnd = getEndDateTime();
        LocalDateTime otherStart = other.getStartDateTime();
        LocalDateTime otherEnd = other.getEndDateTime();
        return thisStart.isBefore(otherEnd) && thisEnd.isAfter(otherStart);
    }

    public boolean involvesDoctor(MedicalProfessional professional) {
        return doctor != null && professional != null && doctor.equals(professional);
    }

    public boolean involvesPatient(Patient p) {
        return patient != null && p != null && patient.equals(p);
    }

    public String getAppointmentId() {
        return appointmentId;
    }

    public void setAppointmentId(String appointmentId) {
        this.appointmentId = appointmentId;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
        touch();
    }

    public LocalTime getTime() {
        return time;
    }

    public void setTime(LocalTime time) {
        this.time = time;
        touch();
    }

    public MedicalProfessional getDoctor() {
        return doctor;
    }

    public void setDoctor(MedicalProfessional doctor) {
        this.doctor = doctor;
        touch();
    }

    public Patient getPatient() {
        return patient;
    }

    public void setPatient(Patient patient) {
        this.patient = patient;
        touch();
    }

    public AppointmentStatus getStatus() {
        return status;
    }

    public void setStatus(AppointmentStatus status) {
        this.status = status;
        touch();
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(int durationMinutes) {
        this.durationMinutes = durationMinutes;
        touch();
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
        touch();
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getLastModifiedAt() {
        return lastModifiedAt;
    }

    private void touch() {
        this.lastModifiedAt = LocalDateTime.now();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Appointment that)) {
            return false;
        }
        return Objects.equals(appointmentId, that.appointmentId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(appointmentId);
    }

    @Override
    public String toString() {
        String patientName = patient != null ? patient.getFullName() : "Unknown";
        String doctorName = doctor != null ? doctor.getFullName() : "Unknown";
        return String.format("%s %s - %s with Dr. %s [%s]",
                date, time, patientName, doctorName, status);
    }
}
