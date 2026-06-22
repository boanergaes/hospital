package com.medscheduler;

import com.medscheduler.model.Patient;
import com.medscheduler.model.VitalSigns;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class PatientTest {

    @Test
    void encapsulatesMedicalHistory() {
        Patient patient = new Patient("Test", "Patient", LocalDate.of(1990, 1, 1), "PAT-50");
        patient.addMedicalHistoryEntry("Asthma");
        patient.addMedicalHistoryEntry("  ");
        patient.addMedicalHistoryEntry("Diabetes");

        assertEquals(2, patient.getMedicalHistory().size());
        assertThrows(UnsupportedOperationException.class,
                () -> patient.getMedicalHistory().add("Should fail"));
    }

    @Test
    void storesVitalSignsHistory() {
        Patient patient = new Patient("Test", "Patient", LocalDate.of(1990, 1, 1), "PAT-51");
        VitalSigns vitals = new VitalSigns("PAT-51", 118, 76, 68, 36.8, 65, 170);
        patient.addVitalSigns(vitals);

        assertNotNull(patient.getLatestVitalSigns());
        assertEquals(118, patient.getLatestVitalSigns().getSystolicBp());
        assertTrue(patient.getLatestVitalSigns().getBmi() > 0);
    }

    @Test
    void patientEqualityBasedOnId() {
        Patient a = new Patient("A", "One", LocalDate.of(1990, 1, 1), "PAT-99");
        Patient b = new Patient("B", "Two", LocalDate.of(1991, 2, 2), "PAT-99");
        assertEquals(a, b);
    }
}
