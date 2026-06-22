package com.medscheduler.model;

import java.io.Serializable;
import java.time.LocalDate;

public class Neurologist extends MedicalProfessional implements Serializable {

    private static final long serialVersionUID = 1L;

    private final NeurologicalDiagnosticWorkflow diagnosticWorkflow;

    public Neurologist() {
        this.diagnosticWorkflow = new NeurologicalDiagnosticWorkflow();
        setDepartment(Department.NEUROLOGY);
    }

    public Neurologist(String firstName, String lastName, LocalDate dateOfBirth,
                       String professionalId) {
        super(firstName, lastName, dateOfBirth, professionalId, Department.NEUROLOGY);
        this.diagnosticWorkflow = new NeurologicalDiagnosticWorkflow();
    }

    @Override
    public String getSpecialty() {
        return "Neurologist";
    }

    @Override
    public DiagnosticWorkflow getDiagnosticWorkflow() {
        return diagnosticWorkflow;
    }

    public String getMriObservations() {
        return ((NeurologicalDiagnosticWorkflow) diagnosticWorkflow).getMriObservations();
    }

    public void setMriObservations(String mriObservations) {
        diagnosticWorkflow.recordDiagnostic(mriObservations);
    }

    public static class NeurologicalDiagnosticWorkflow implements DiagnosticWorkflow {

        private static final long serialVersionUID = 1L;
        private String mriObservations = "";

        public String getMriObservations() {
            return mriObservations;
        }

        @Override
        public String getDiagnosticSummary() {
            return mriObservations.isBlank() ? "No MRI observations recorded." : mriObservations;
        }

        @Override
        public void recordDiagnostic(String data) {
            this.mriObservations = data != null ? data.trim() : "";
        }

        @Override
        public String getDiagnosticFormTitle() {
            return "Neurologist MRI Observations Form";
        }
    }
}
