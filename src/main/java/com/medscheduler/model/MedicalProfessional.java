package com.medscheduler.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

public abstract class MedicalProfessional extends Person implements Serializable {

    private static final long serialVersionUID = 1L;

    private String professionalId;
    private Department department;
    private Schedule schedule;
    private String licenseNumber;

    protected MedicalProfessional() {
        this.schedule = new Schedule();
    }

    protected MedicalProfessional(String firstName, String lastName, LocalDate dateOfBirth,
                                  String professionalId, Department department) {
        super(firstName, lastName, dateOfBirth);
        this.professionalId = professionalId;
        this.department = department;
        this.schedule = new Schedule();
    }

    public abstract String getSpecialty();

    public abstract DiagnosticWorkflow getDiagnosticWorkflow();

    public String getProfessionalId() {
        return professionalId;
    }

    public void setProfessionalId(String professionalId) {
        this.professionalId = professionalId;
    }

    public Department getDepartment() {
        return department;
    }

    public void setDepartment(Department department) {
        this.department = department;
    }

    public Schedule getSchedule() {
        return schedule;
    }

    public void setSchedule(Schedule schedule) {
        this.schedule = schedule != null ? schedule : new Schedule();
    }

    public String getLicenseNumber() {
        return licenseNumber;
    }

    public void setLicenseNumber(String licenseNumber) {
        this.licenseNumber = licenseNumber;
    }

    public boolean isAvailableAt(java.time.LocalDate date, java.time.LocalTime time) {
        return schedule.isAvailableAt(date, time);
    }

    @Override
    public String getRoleDescription() {
        return getSpecialty();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof MedicalProfessional that)) {
            return false;
        }
        if (!super.equals(o)) {
            return false;
        }
        return Objects.equals(professionalId, that.professionalId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), professionalId);
    }

    @Override
    public String toString() {
        return "Dr. " + getFullName() + " [" + professionalId + ", " + getSpecialty() + "]";
    }
}
