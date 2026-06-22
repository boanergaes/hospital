package com.medscheduler.ui;

import com.medscheduler.AppContext;
import com.medscheduler.model.Appointment;
import com.medscheduler.model.Cardiologist;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class CardiologistDiagnosticPanel extends JPanel {

    public static final String SCREEN_ID = "cardiology-diagnostics";

    private final NavigationListener navigationListener;
    private final JComboBox<Cardiologist> cardiologistCombo = new JComboBox<>();
    private final JComboBox<Appointment> appointmentCombo = new JComboBox<>();
    private final JTextArea ecgNotesArea = UiTheme.styleTextArea(new JTextArea(12, 50));
    private final JTextArea summaryArea = UiTheme.styleTextArea(new JTextArea(6, 50));

    public CardiologistDiagnosticPanel(NavigationListener navigationListener) {
        this.navigationListener = navigationListener;
        setLayout(new BorderLayout());
        setBackground(UiTheme.BACKGROUND);
        add(UiTheme.createHeader("Cardiologist Diagnostic Form",
                "Record ECG notes and cardiac diagnostic assessments"), BorderLayout.NORTH);
        add(buildForm(), BorderLayout.CENTER);
        add(buildActions(), BorderLayout.SOUTH);
    }

    public void refreshData() {
        cardiologistCombo.removeAllItems();
        AppContext.getInstance().getEngine().getAllProfessionals().stream()
                .filter(Cardiologist.class::isInstance)
                .map(Cardiologist.class::cast)
                .forEach(cardiologistCombo::addItem);
        refreshAppointments();
    }

    private void refreshAppointments() {
        appointmentCombo.removeAllItems();
        Cardiologist cardio = (Cardiologist) cardiologistCombo.getSelectedItem();
        if (cardio == null) {
            return;
        }
        List<Appointment> appointments = AppContext.getInstance().getEngine().getAllAppointments();
        appointments.stream()
                .filter(a -> a.getDoctor() != null && a.getDoctor().equals(cardio))
                .forEach(appointmentCombo::addItem);
    }

    private JPanel buildForm() {
        JPanel form = new JPanel(new MigLayout("insets 20, fill", "[140][grow,fill]", "[][][][][grow][]"));
        form.setBackground(UiTheme.PANEL_BG);

        form.add(new JLabel("Cardiologist:"));
        form.add(cardiologistCombo, "wrap");
        form.add(new JLabel("Appointment:"));
        form.add(appointmentCombo, "wrap");

        cardiologistCombo.addActionListener(e -> {
            refreshAppointments();
            loadExistingNotes();
        });
        appointmentCombo.addActionListener(e -> loadExistingNotes());

        form.add(new JLabel("ECG Notes:*"), "top");
        ecgNotesArea.setLineWrap(true);
        ecgNotesArea.setWrapStyleWord(true);
        form.add(UiTheme.styleScrollPane(new JScrollPane(ecgNotesArea)), "grow, wrap");

        form.add(new JLabel("Diagnostic Summary:"), "top");
        summaryArea.setEditable(false);
        summaryArea.setLineWrap(true);
        summaryArea.setBackground(new Color(0xF8, 0xF9, 0xFA));
        form.add(UiTheme.styleScrollPane(new JScrollPane(summaryArea)), "grow");

        return form;
    }

    private void loadExistingNotes() {
        Cardiologist cardio = (Cardiologist) cardiologistCombo.getSelectedItem();
        if (cardio == null) {
            return;
        }
        ecgNotesArea.setText(cardio.getEcgNotes());
        summaryArea.setText(cardio.getDiagnosticWorkflow().getDiagnosticSummary());
    }

    private JPanel buildActions() {
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.setBackground(UiTheme.BACKGROUND);

        JButton save = UiTheme.primaryButton("Save ECG Notes");
        save.addActionListener(e -> saveNotes());

        JButton preview = UiTheme.secondaryButton("Preview Summary");
        preview.addActionListener(e -> {
            Cardiologist cardio = (Cardiologist) cardiologistCombo.getSelectedItem();
            if (cardio != null) {
                cardio.setEcgNotes(ecgNotesArea.getText().trim());
                summaryArea.setText(cardio.getDiagnosticWorkflow().getDiagnosticSummary());
            }
        });

        JButton back = UiTheme.secondaryButton("Back to Dashboard");
        back.addActionListener(e -> navigationListener.navigateTo(DashboardPanel.SCREEN_ID));

        actions.add(preview);
        actions.add(save);
        actions.add(back);
        return actions;
    }

    private void saveNotes() {
        Cardiologist cardio = (Cardiologist) cardiologistCombo.getSelectedItem();
        if (cardio == null) {
            UiTheme.showError(this, "No cardiologist available.");
            return;
        }
        String notes = ecgNotesArea.getText().trim();
        if (notes.isBlank()) {
            UiTheme.showError(this, "ECG notes cannot be empty.");
            return;
        }
        cardio.setEcgNotes(notes);
        Appointment appt = (Appointment) appointmentCombo.getSelectedItem();
        if (appt != null) {
            appt.setNotes("ECG: " + notes);
        }
        AppContext.getInstance().saveData();
        summaryArea.setText(cardio.getDiagnosticWorkflow().getDiagnosticSummary());
        UiTheme.showInfo(this, "ECG diagnostic notes saved.");
    }
}
