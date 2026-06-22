package com.medscheduler.engine;

import com.medscheduler.model.Appointment;
import com.medscheduler.model.AppointmentStatus;
import com.medscheduler.model.MedicalProfessional;
import com.medscheduler.model.Patient;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ConflictDetector {

    public boolean hasDoctorConflict(Appointment candidate, List<Appointment> existing) {
        return findDoctorConflict(candidate, existing).isPresent();
    }

    public boolean hasPatientConflict(Appointment candidate, List<Appointment> existing) {
        return findPatientConflict(candidate, existing).isPresent();
    }

    public boolean hasAnyConflict(Appointment candidate, List<Appointment> existing) {
        return hasDoctorConflict(candidate, existing) || hasPatientConflict(candidate, existing);
    }

    public Optional<Appointment> findDoctorConflict(Appointment candidate, List<Appointment> existing) {
        if (candidate == null || candidate.getDoctor() == null) {
            return Optional.empty();
        }
        return existing.stream()
                .filter(a -> !a.equals(candidate))
                .filter(a -> candidate.involvesDoctor(a.getDoctor()))
                .filter(a -> candidate.overlaps(a))
                .findFirst();
    }

    public Optional<Appointment> findPatientConflict(Appointment candidate, List<Appointment> existing) {
        if (candidate == null || candidate.getPatient() == null) {
            return Optional.empty();
        }
        return existing.stream()
                .filter(a -> !a.equals(candidate))
                .filter(a -> candidate.involvesPatient(a.getPatient()))
                .filter(a -> candidate.overlaps(a))
                .findFirst();
    }

    public List<String> validateBooking(Appointment candidate, List<Appointment> existing) {
        List<String> errors = new ArrayList<>();
        if (candidate.getDate() == null) {
            errors.add("Appointment date is required.");
        }
        if (candidate.getTime() == null) {
            errors.add("Appointment time is required.");
        }
        if (candidate.getDoctor() == null) {
            errors.add("A doctor must be selected.");
        }
        if (candidate.getPatient() == null) {
            errors.add("A patient must be selected.");
        }
        if (candidate.getDate() != null && candidate.getTime() != null && candidate.getDoctor() != null) {
            if (!candidate.getDoctor().isAvailableAt(candidate.getDate(), candidate.getTime())) {
                errors.add("Doctor is not available at the selected date and time.");
            }
        }
        findDoctorConflict(candidate, existing).ifPresent(conflict ->
                errors.add("Doctor double-booking: conflicts with " + conflict));
        findPatientConflict(candidate, existing).ifPresent(conflict ->
                errors.add("Patient double-booking: conflicts with " + conflict));
        return errors;
    }

    public List<Appointment> findAppointmentsForDoctorOnDate(MedicalProfessional doctor,
                                                             LocalDate date,
                                                             List<Appointment> appointments) {
        return appointments.stream()
                .filter(a -> a.getDate() != null && a.getDate().equals(date))
                .filter(a -> a.involvesDoctor(doctor))
                .filter(a -> a.getStatus() != AppointmentStatus.CANCELLED)
                .toList();
    }

    public List<LocalTime> getAvailableTimeSlots(MedicalProfessional doctor,
                                                  LocalDate date,
                                                  List<Appointment> appointments,
                                                  LocalTime dayStart,
                                                  LocalTime dayEnd,
                                                  int slotMinutes) {
        List<LocalTime> available = new ArrayList<>();
        LocalTime current = dayStart;
        while (current.plusMinutes(slotMinutes).compareTo(dayEnd) <= 0) {
            if (doctor.isAvailableAt(date, current)) {
                Appointment probe = new Appointment(date, current, doctor, new Patient());
                probe.setDurationMinutes(slotMinutes);
                if (!hasDoctorConflict(probe, appointments)) {
                    available.add(current);
                }
            }
            current = current.plusMinutes(slotMinutes);
        }
        return available;
    }
}
