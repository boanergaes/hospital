package com.medscheduler.persistence;

import com.medscheduler.engine.AppointmentEngine;
import com.medscheduler.model.Appointment;
import com.medscheduler.model.Cardiologist;
import com.medscheduler.model.GeneralPractitioner;
import com.medscheduler.model.MedicalProfessional;
import com.medscheduler.model.Neurologist;
import com.medscheduler.model.Patient;
import com.medscheduler.model.TimeSlot;
import com.medscheduler.util.IdGenerator;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class SerializationManager {

    private static final String DATA_DIR = "data";
    private static final String PATIENTS_FILE = "patients.dat";
    private static final String PROFESSIONALS_FILE = "professionals.dat";
    private static final String APPOINTMENTS_FILE = "appointments.dat";

    private final Path dataDirectory;

    public SerializationManager() {
        this(Path.of(DATA_DIR));
    }

    public SerializationManager(Path dataDirectory) {
        this.dataDirectory = dataDirectory;
    }

    public void save(AppointmentEngine engine) throws IOException {
        Files.createDirectories(dataDirectory);
        writeList(dataDirectory.resolve(PATIENTS_FILE), engine.getAllPatients());
        writeList(dataDirectory.resolve(PROFESSIONALS_FILE), engine.getAllProfessionals());
        writeList(dataDirectory.resolve(APPOINTMENTS_FILE), engine.getAllAppointments());
    }

    public void load(AppointmentEngine engine) throws IOException, ClassNotFoundException {
        List<Patient> patients = readList(dataDirectory.resolve(PATIENTS_FILE));
        List<MedicalProfessional> professionals = readList(dataDirectory.resolve(PROFESSIONALS_FILE));
        List<Appointment> appointments = readList(dataDirectory.resolve(APPOINTMENTS_FILE));

        if (professionals.isEmpty()) {
            professionals = createDefaultProfessionals();
        }

        engine.loadFromPersistence(patients, professionals, appointments);
        syncIdCounters(patients, professionals);
    }

    private void syncIdCounters(List<Patient> patients, List<MedicalProfessional> professionals) {
        int maxPatient = patients.stream()
                .map(Patient::getPatientId)
                .filter(id -> id != null && id.startsWith("PAT-"))
                .mapToInt(id -> {
                    try {
                        return Integer.parseInt(id.substring(4));
                    } catch (NumberFormatException e) {
                        return 0;
                    }
                })
                .max().orElse(1000);
        IdGenerator.syncPatientCounter(maxPatient);

        int maxProf = professionals.stream()
                .map(MedicalProfessional::getProfessionalId)
                .filter(id -> id != null && id.contains("-"))
                .mapToInt(id -> {
                    try {
                        return Integer.parseInt(id.substring(id.lastIndexOf('-') + 1));
                    } catch (NumberFormatException e) {
                        return 0;
                    }
                })
                .max().orElse(100);
        IdGenerator.syncProfessionalCounter(maxProf);
    }

    private List<MedicalProfessional> createDefaultProfessionals() {
        List<MedicalProfessional> defaults = new ArrayList<>();

        GeneralPractitioner gp = new GeneralPractitioner("Sarah", "Mitchell",
                LocalDate.of(1980, 3, 15), IdGenerator.generateProfessionalId("GP"));
        gp.setEmail("s.mitchell@medscheduler.local");
        addDefaultSchedule(gp);
        defaults.add(gp);

        Cardiologist cardio = new Cardiologist("James", "Chen",
                LocalDate.of(1975, 7, 22), IdGenerator.generateProfessionalId("CARD"));
        cardio.setEmail("j.chen@medscheduler.local");
        addDefaultSchedule(cardio);
        defaults.add(cardio);

        Neurologist neuro = new Neurologist("Emily", "Patel",
                LocalDate.of(1982, 11, 8), IdGenerator.generateProfessionalId("NEUR"));
        neuro.setEmail("e.patel@medscheduler.local");
        addDefaultSchedule(neuro);
        defaults.add(neuro);

        return defaults;
    }

    private void addDefaultSchedule(MedicalProfessional professional) {
        for (DayOfWeek day : new DayOfWeek[]{DayOfWeek.MONDAY, DayOfWeek.TUESDAY,
                DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY}) {
            professional.getSchedule().addTimeSlot(
                    new TimeSlot(day, LocalTime.of(8, 0), LocalTime.of(12, 0)));
            professional.getSchedule().addTimeSlot(
                    new TimeSlot(day, LocalTime.of(13, 0), LocalTime.of(17, 0)));
        }
    }

    private <T extends Serializable> void writeList(Path path, List<T> items) throws IOException {
        try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(path))) {
            out.writeObject(new ArrayList<>(items));
        }
    }

    @SuppressWarnings("unchecked")
    private <T> List<T> readList(Path path) throws IOException, ClassNotFoundException {
        if (!Files.exists(path)) {
            return new ArrayList<>();
        }
        try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(path))) {
            return (List<T>) in.readObject();
        }
    }
}
