package com.medscheduler.engine;

import com.medscheduler.model.Appointment;
import com.medscheduler.model.AppointmentStatus;
import com.medscheduler.model.Department;
import com.medscheduler.model.MedicalProfessional;
import com.medscheduler.model.Patient;
import com.medscheduler.model.VitalSigns;
import com.medscheduler.util.IdGenerator;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class AppointmentEngine {

    private final List<Patient> patients = new ArrayList<>();
    private final List<MedicalProfessional> professionals = new ArrayList<>();
    private final List<Appointment> appointments = new ArrayList<>();
    private final ConflictDetector conflictDetector = new ConflictDetector();

    public Patient registerPatient(Patient patient) {
        if (patient.getPatientId() == null || patient.getPatientId().isBlank()) {
            patient.setPatientId(IdGenerator.generatePatientId());
        }
        patients.add(patient);
        return patient;
    }

    public Optional<Patient> findPatientById(String patientId) {
        return patients.stream()
                .filter(p -> p.getPatientId().equalsIgnoreCase(patientId))
                .findFirst();
    }

    public List<Patient> getAllPatients() {
        return List.copyOf(patients);
    }

    public void addProfessional(MedicalProfessional professional) {
        professionals.add(professional);
    }

    public List<MedicalProfessional> getAllProfessionals() {
        return List.copyOf(professionals);
    }

    public List<MedicalProfessional> getProfessionalsByDepartment(Department department) {
        return professionals.stream()
                .filter(p -> p.getDepartment() == department)
                .collect(Collectors.toList());
    }

    public List<Appointment> getAllAppointments() {
        return List.copyOf(appointments);
    }

    public List<String> bookAppointment(Appointment appointment) {
        List<String> errors = conflictDetector.validateBooking(appointment, appointments);
        if (!errors.isEmpty()) {
            return errors;
        }
        appointment.setStatus(AppointmentStatus.SCHEDULED);
        appointments.add(appointment);
        return List.of();
    }

    public List<String> rescheduleAppointment(Appointment appointment, LocalDate newDate, LocalTime newTime) {
        AppointmentStatus previousStatus = appointment.getStatus();
        appointment.setStatus(AppointmentStatus.CANCELLED);
        Appointment candidate = new Appointment(newDate, newTime, appointment.getDoctor(), appointment.getPatient());
        candidate.setDurationMinutes(appointment.getDurationMinutes());
        candidate.setNotes(appointment.getNotes());
        List<String> errors = conflictDetector.validateBooking(candidate, appointments);
        if (!errors.isEmpty()) {
            appointment.setStatus(previousStatus);
            return errors;
        }
        appointment.setStatus(AppointmentStatus.RESCHEDULED);
        candidate.setStatus(AppointmentStatus.SCHEDULED);
        appointments.add(candidate);
        return List.of();
    }

    public boolean cancelAppointment(Appointment appointment) {
        if (appointment == null) {
            return false;
        }
        appointment.setStatus(AppointmentStatus.CANCELLED);
        return true;
    }

    public void recordVitalSigns(String patientId, VitalSigns vitalSigns) {
        findPatientById(patientId).ifPresent(p -> p.addVitalSigns(vitalSigns));
    }

    public List<Appointment> searchAppointments(LocalDate date, Department department,
                                                 MedicalProfessional specialist) {
        return appointments.stream()
                .filter(a -> a.getStatus() != AppointmentStatus.CANCELLED)
                .filter(a -> date == null || (a.getDate() != null && a.getDate().equals(date)))
                .filter(a -> department == null || (a.getDoctor() != null && a.getDoctor().getDepartment() == department))
                .filter(a -> specialist == null || (a.getDoctor() != null && a.getDoctor().equals(specialist)))
                .sorted(Comparator.comparing(Appointment::getDate).thenComparing(Appointment::getTime))
                .collect(Collectors.toList());
    }

    public List<Appointment> getPatientHistory(String patientId) {
        return appointments.stream()
                .filter(a -> a.getPatient() != null && patientId.equalsIgnoreCase(a.getPatient().getPatientId()))
                .sorted(Comparator.comparing(Appointment::getDate, Comparator.nullsLast(Comparator.reverseOrder()))
                        .thenComparing(Appointment::getTime, Comparator.nullsLast(Comparator.reverseOrder())))
                .collect(Collectors.toList());
    }

    public List<Appointment> getDoctorDailySummary(MedicalProfessional doctor, LocalDate date) {
        return conflictDetector.findAppointmentsForDoctorOnDate(doctor, date, appointments);
    }

    public List<LocalTime> getAvailableSlots(MedicalProfessional doctor, LocalDate date) {
        return conflictDetector.getAvailableTimeSlots(doctor, date, appointments,
                LocalTime.of(8, 0), LocalTime.of(17, 0), Appointment.DEFAULT_DURATION_MINUTES);
    }

    public ConflictDetector getConflictDetector() {
        return conflictDetector;
    }

    public void loadFromPersistence(List<Patient> loadedPatients,
                                    List<MedicalProfessional> loadedProfessionals,
                                    List<Appointment> loadedAppointments) {
        patients.clear();
        patients.addAll(loadedPatients);
        professionals.clear();
        professionals.addAll(loadedProfessionals);
        appointments.clear();
        appointments.addAll(loadedAppointments);
    }
}
