package com.medscheduler.ui;

import com.medscheduler.AppContext;
import com.medscheduler.model.Appointment;
import com.medscheduler.model.MedicalProfessional;
import com.medscheduler.model.Patient;
import com.medscheduler.util.DateHelper;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class AppointmentHistoryPanel extends JPanel {

    public static final String SCREEN_ID = "history-reports";

    private final NavigationListener navigationListener;
    private final JComboBox<Patient> patientCombo = new JComboBox<>();
    private final JComboBox<MedicalProfessional> doctorCombo = new JComboBox<>();
    private final JTextField summaryDateField = UiTheme.styleTextField(new JTextField(12));
    private final DefaultTableModel patientHistoryModel = new DefaultTableModel(
            new String[]{"Date", "Time", "Doctor", "Department", "Status", "Notes"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final DefaultTableModel doctorSummaryModel = new DefaultTableModel(
            new String[]{"Time", "Patient", "Status", "Notes"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    public AppointmentHistoryPanel(NavigationListener navigationListener) {
        this.navigationListener = navigationListener;
        setLayout(new BorderLayout());
        setBackground(UiTheme.BACKGROUND);
        add(UiTheme.createHeader("Appointment History & Reports",
                "Per-patient history and per-doctor daily summaries"), BorderLayout.NORTH);
        add(buildContent(), BorderLayout.CENTER);
        add(buildActions(), BorderLayout.SOUTH);
        summaryDateField.setText(DateHelper.formatDate(LocalDate.now()));
    }

    public void refreshData() {
        patientCombo.removeAllItems();
        doctorCombo.removeAllItems();
        AppContext.getInstance().getEngine().getAllPatients().forEach(patientCombo::addItem);
        AppContext.getInstance().getEngine().getAllProfessionals().forEach(doctorCombo::addItem);
    }

    private JPanel buildContent() {
        JPanel content = new JPanel(new MigLayout("insets 16, fill", "[grow][grow]", "[top][grow]"));
        content.setBackground(UiTheme.BACKGROUND);

        JPanel patientPanel = new JPanel(new BorderLayout());
        patientPanel.setBackground(UiTheme.PANEL_BG);
        patientPanel.setBorder(UiTheme.titledSectionBorder("Patient Appointment History"));
        JPanel patientTop = new JPanel(new FlowLayout(FlowLayout.LEFT));
        patientTop.setBackground(UiTheme.PANEL_BG);
        patientTop.add(new JLabel("Patient:"));
        patientTop.add(patientCombo);
        JButton loadHistory = UiTheme.secondaryButton("Load History");
        loadHistory.addActionListener(e -> loadPatientHistory());
        patientTop.add(loadHistory);
        patientPanel.add(patientTop, BorderLayout.NORTH);
        patientPanel.add(UiTheme.styleScrollPane(new JScrollPane(new JTable(patientHistoryModel))), BorderLayout.CENTER);

        JPanel doctorPanel = new JPanel(new BorderLayout());
        doctorPanel.setBackground(UiTheme.PANEL_BG);
        doctorPanel.setBorder(UiTheme.titledSectionBorder("Doctor Daily Summary"));
        JPanel doctorTop = new JPanel(new FlowLayout(FlowLayout.LEFT));
        doctorTop.setBackground(UiTheme.PANEL_BG);
        doctorTop.add(new JLabel("Doctor:"));
        doctorTop.add(doctorCombo);
        doctorTop.add(new JLabel("Date:"));
        doctorTop.add(summaryDateField);
        JButton loadSummary = UiTheme.secondaryButton("Load Summary");
        loadSummary.addActionListener(e -> loadDoctorSummary());
        doctorTop.add(loadSummary);
        doctorPanel.add(doctorTop, BorderLayout.NORTH);
        doctorPanel.add(UiTheme.styleScrollPane(new JScrollPane(new JTable(doctorSummaryModel))), BorderLayout.CENTER);

        content.add(patientPanel, "grow");
        content.add(doctorPanel, "grow");
        return content;
    }

    private JPanel buildActions() {
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.setBackground(UiTheme.BACKGROUND);
        JButton back = UiTheme.secondaryButton("Back to Dashboard");
        back.addActionListener(e -> navigationListener.navigateTo(DashboardPanel.SCREEN_ID));
        actions.add(back);
        return actions;
    }

    private void loadPatientHistory() {
        Patient patient = (Patient) patientCombo.getSelectedItem();
        if (patient == null) {
            UiTheme.showError(this, "Select a patient.");
            return;
        }
        patientHistoryModel.setRowCount(0);
        List<Appointment> history = AppContext.getInstance().getEngine()
                .getPatientHistory(patient.getPatientId());
        for (Appointment a : history) {
            patientHistoryModel.addRow(new Object[]{
                    a.getDate(),
                    a.getTime(),
                    a.getDoctor() != null ? a.getDoctor().getFullName() : "-",
                    a.getDoctor() != null ? a.getDoctor().getDepartment() : "-",
                    a.getStatus(),
                    a.getNotes() != null ? a.getNotes() : ""
            });
        }
    }

    private void loadDoctorSummary() {
        MedicalProfessional doctor = (MedicalProfessional) doctorCombo.getSelectedItem();
        if (doctor == null) {
            UiTheme.showError(this, "Select a doctor.");
            return;
        }
        LocalDate date;
        try {
            date = DateHelper.parseDate(summaryDateField.getText().trim());
        } catch (DateTimeParseException e) {
            UiTheme.showError(this, "Invalid date format. Use yyyy-MM-dd.");
            return;
        }
        doctorSummaryModel.setRowCount(0);
        List<Appointment> summary = AppContext.getInstance().getEngine()
                .getDoctorDailySummary(doctor, date);
        for (Appointment a : summary) {
            doctorSummaryModel.addRow(new Object[]{
                    a.getTime(),
                    a.getPatient() != null ? a.getPatient().getFullName() : "-",
                    a.getStatus(),
                    a.getNotes() != null ? a.getNotes() : ""
            });
        }
    }
}
