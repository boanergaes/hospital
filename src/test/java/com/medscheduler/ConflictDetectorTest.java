package com.medscheduler;

import com.medscheduler.engine.AppointmentEngine;
import com.medscheduler.engine.ConflictDetector;
import com.medscheduler.model.Appointment;
import com.medscheduler.model.AppointmentStatus;
import com.medscheduler.model.GeneralPractitioner;
import com.medscheduler.model.Patient;
import com.medscheduler.model.TimeSlot;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ConflictDetectorTest {

    private ConflictDetector detector;
    private GeneralPractitioner doctor;
    private Patient patient;
    private Patient otherPatient;

    @BeforeEach
    void setUp() {
        detector = new ConflictDetector();
        doctor = new GeneralPractitioner("Test", "Doctor", LocalDate.of(1980, 1, 1), "GP-1");
        for (DayOfWeek day : DayOfWeek.values()) {
            if (day != DayOfWeek.SATURDAY && day != DayOfWeek.SUNDAY) {
                doctor.getSchedule().addTimeSlot(new TimeSlot(day, LocalTime.of(8, 0), LocalTime.of(17, 0)));
            }
        }
        patient = new Patient("Jane", "Doe", LocalDate.of(1990, 5, 10), "PAT-1");
        otherPatient = new Patient("John", "Smith", LocalDate.of(1985, 3, 20), "PAT-2");
    }

    @Test
    void detectsDoctorDoubleBooking() {
        LocalDate date = nextWeekday();
        Appointment existing = new Appointment(date, LocalTime.of(9, 0), doctor, patient);
        existing.setStatus(AppointmentStatus.SCHEDULED);

        Appointment conflict = new Appointment(date, LocalTime.of(9, 15), doctor, otherPatient);
        List<Appointment> appointments = new ArrayList<>(List.of(existing));

        assertTrue(detector.hasDoctorConflict(conflict, appointments));
        assertFalse(detector.hasPatientConflict(conflict, appointments));
    }

    @Test
    void detectsPatientDoubleBooking() {
        LocalDate date = nextWeekday();
        GeneralPractitioner otherDoctor = new GeneralPractitioner("Other", "Doc",
                LocalDate.of(1975, 1, 1), "GP-2");
        addWeekdaySchedule(otherDoctor);

        Appointment existing = new Appointment(date, LocalTime.of(10, 0), doctor, patient);
        Appointment conflict = new Appointment(date, LocalTime.of(10, 0), otherDoctor, patient);
        List<Appointment> appointments = List.of(existing);

        assertTrue(detector.hasPatientConflict(conflict, appointments));
    }

    @Test
    void cancelledAppointmentsDoNotConflict() {
        LocalDate date = nextWeekday();
        Appointment cancelled = new Appointment(date, LocalTime.of(11, 0), doctor, patient);
        cancelled.setStatus(AppointmentStatus.CANCELLED);

        Appointment candidate = new Appointment(date, LocalTime.of(11, 0), doctor, otherPatient);
        assertFalse(detector.hasDoctorConflict(candidate, List.of(cancelled)));
    }

    @Test
    void validateBookingRejectsUnavailableDoctor() {
        LocalDate date = nextWeekday().with(DayOfWeek.SATURDAY);
        Appointment candidate = new Appointment(date, LocalTime.of(9, 0), doctor, patient);
        List<String> errors = detector.validateBooking(candidate, List.of());
        assertTrue(errors.stream().anyMatch(e -> e.contains("not available")));
    }

    private LocalDate nextWeekday() {
        LocalDate date = LocalDate.now();
        while (date.getDayOfWeek() == DayOfWeek.SATURDAY || date.getDayOfWeek() == DayOfWeek.SUNDAY) {
            date = date.plusDays(1);
        }
        return date;
    }

    private void addWeekdaySchedule(GeneralPractitioner gp) {
        for (DayOfWeek day : DayOfWeek.values()) {
            if (day != DayOfWeek.SATURDAY && day != DayOfWeek.SUNDAY) {
                gp.getSchedule().addTimeSlot(new TimeSlot(day, LocalTime.of(8, 0), LocalTime.of(17, 0)));
            }
        }
    }
}
