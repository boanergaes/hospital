package com.medscheduler.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.concurrent.atomic.AtomicInteger;

public final class IdGenerator {

    private static final AtomicInteger PATIENT_COUNTER = new AtomicInteger(1000);
    private static final AtomicInteger PROFESSIONAL_COUNTER = new AtomicInteger(100);

    private IdGenerator() {
    }

    public static String generatePatientId() {
        return "PAT-" + PATIENT_COUNTER.incrementAndGet();
    }

    public static String generateProfessionalId(String prefix) {
        return prefix + "-" + PROFESSIONAL_COUNTER.incrementAndGet();
    }

    public static void syncPatientCounter(int maxExisting) {
        PATIENT_COUNTER.updateAndGet(current -> Math.max(current, maxExisting));
    }

    public static void syncProfessionalCounter(int maxExisting) {
        PROFESSIONAL_COUNTER.updateAndGet(current -> Math.max(current, maxExisting));
    }
}
