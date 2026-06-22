package com.medscheduler.model;

import java.io.Serializable;
import java.time.LocalDate;

public class Cardiologist extends MedicalProfessional implements Serializable {

    private static final long serialVersionUID = 1L;

    private final CardiacDiagnosticWorkflow diagnosticWorkflow;

    public Cardiologist() {
        this.diagnosticWorkflow = new CardiacDiagnosticWorkflow();
        setDepartment(Department.CARDIOLOGY);
    }

    public Cardiologist(String firstName, String lastName, LocalDate dateOfBirth,
                        String professionalId) {
        super(firstName, lastName, dateOfBirth, professionalId, Department.CARDIOLOGY);
        this.diagnosticWorkflow = new CardiacDiagnosticWorkflow();
    }

    @Override
    public String getSpecialty() {
        return "Cardiologist";
    }

    @Override
    public DiagnosticWorkflow getDiagnosticWorkflow() {
        return diagnosticWorkflow;
    }

    public String getEcgNotes() {
        return ((CardiacDiagnosticWorkflow) diagnosticWorkflow).getEcgNotes();
    }

    public void setEcgNotes(String ecgNotes) {
        diagnosticWorkflow.recordDiagnostic(ecgNotes);
    }

    public static class CardiacDiagnosticWorkflow implements DiagnosticWorkflow {

        private static final long serialVersionUID = 1L;
        private String ecgNotes = "";

        public String getEcgNotes() {
            return ecgNotes;
        }

        @Override
        public String getDiagnosticSummary() {
            return ecgNotes.isBlank() ? "No ECG notes recorded." : ecgNotes;
        }

        @Override
        public void recordDiagnostic(String data) {
            this.ecgNotes = data != null ? data.trim() : "";
        }

        @Override
        public String getDiagnosticFormTitle() {
            return "Cardiologist ECG Diagnostic Form";
        }
    }
}
