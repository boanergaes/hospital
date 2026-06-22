package com.medscheduler.model;

import java.io.Serializable;
import java.time.LocalDate;

public class GeneralPractitioner extends MedicalProfessional implements Serializable {

    private static final long serialVersionUID = 1L;

    private final GeneralDiagnosticWorkflow diagnosticWorkflow;

    public GeneralPractitioner() {
        this.diagnosticWorkflow = new GeneralDiagnosticWorkflow();
        setDepartment(Department.GENERAL_PRACTICE);
    }

    public GeneralPractitioner(String firstName, String lastName, LocalDate dateOfBirth,
                               String professionalId) {
        super(firstName, lastName, dateOfBirth, professionalId, Department.GENERAL_PRACTICE);
        this.diagnosticWorkflow = new GeneralDiagnosticWorkflow();
    }

    @Override
    public String getSpecialty() {
        return "General Practitioner";
    }

    @Override
    public DiagnosticWorkflow getDiagnosticWorkflow() {
        return diagnosticWorkflow;
    }

    private static class GeneralDiagnosticWorkflow implements DiagnosticWorkflow {

        private static final long serialVersionUID = 1L;
        private String consultationNotes = "";

        @Override
        public String getDiagnosticSummary() {
            return consultationNotes.isBlank() ? "No consultation notes recorded." : consultationNotes;
        }

        @Override
        public void recordDiagnostic(String data) {
            this.consultationNotes = data != null ? data.trim() : "";
        }

        @Override
        public String getDiagnosticFormTitle() {
            return "General Consultation Notes";
        }
    }
}
