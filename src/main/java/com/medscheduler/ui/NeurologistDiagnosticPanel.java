package com.medscheduler.ui;

import com.medscheduler.AppContext;
import com.medscheduler.model.Appointment;
import com.medscheduler.model.Neurologist;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class NeurologistDiagnosticPanel extends JPanel {

    public static final String SCREEN_ID = "neurology-diagnostics";

    private final NavigationListener navigationListener;
    private final JComboBox<Neurologist> neurologistCombo = new JComboBox<>();
    private final JComboBox<Appointment> appointmentCombo = new JComboBox<>();
    private final JTextArea mriArea = UiTheme.styleTextArea(new JTextArea(12, 50));
    private final JTextArea summaryArea = UiTheme.styleTextArea(new JTextArea(6, 50));

    public NeurologistDiagnosticPanel(NavigationListener navigationListener) {
        this.navigationListener = navigationListener;
        setLayout(new BorderLayout());
        setBackground(UiTheme.BACKGROUND);
        add(UiTheme.createHeader("Neurologist Diagnostic Form",
                "Record MRI observations and neurological assessments"), BorderLayout.NORTH);
        add(buildForm(), BorderLayout.CENTER);
        add(buildActions(), BorderLayout.SOUTH);
    }

    public void refreshData() {
        neurologistCombo.removeAllItems();
        AppContext.getInstance().getEngine().getAllProfessionals().stream()
                .filter(Neurologist.class::isInstance)
                .map(Neurologist.class::cast)
                .forEach(neurologistCombo::addItem);
        refreshAppointments();
    }

    private void refreshAppointments() {
        appointmentCombo.removeAllItems();
        Neurologist neuro = (Neurologist) neurologistCombo.getSelectedItem();
        if (neuro == null) {
            return;
        }
        List<Appointment> appointments = AppContext.getInstance().getEngine().getAllAppointments();
        appointments.stream()
                .filter(a -> a.getDoctor() != null && a.getDoctor().equals(neuro))
                .forEach(appointmentCombo::addItem);
    }

    private JPanel buildForm() {
        JPanel form = new JPanel(new MigLayout("insets 20, fill", "[140][grow,fill]", "[][][][][grow][]"));
        form.setBackground(UiTheme.PANEL_BG);

        form.add(new JLabel("Neurologist:"));
        form.add(neurologistCombo, "wrap");
        form.add(new JLabel("Appointment:"));
        form.add(appointmentCombo, "wrap");

        neurologistCombo.addActionListener(e -> {
            refreshAppointments();
            loadExistingNotes();
        });
        appointmentCombo.addActionListener(e -> loadExistingNotes());

        form.add(new JLabel("MRI Observations:*"), "top");
        mriArea.setLineWrap(true);
        mriArea.setWrapStyleWord(true);
        form.add(UiTheme.styleScrollPane(new JScrollPane(mriArea)), "grow, wrap");

        form.add(new JLabel("Diagnostic Summary:"), "top");
        summaryArea.setEditable(false);
        summaryArea.setLineWrap(true);
        summaryArea.setBackground(new Color(0xF8, 0xF9, 0xFA));
        form.add(UiTheme.styleScrollPane(new JScrollPane(summaryArea)), "grow");

        return form;
    }

    private void loadExistingNotes() {
        Neurologist neuro = (Neurologist) neurologistCombo.getSelectedItem();
        if (neuro == null) {
            return;
        }
        mriArea.setText(neuro.getMriObservations());
        summaryArea.setText(neuro.getDiagnosticWorkflow().getDiagnosticSummary());
    }

    private JPanel buildActions() {
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.setBackground(UiTheme.BACKGROUND);

        JButton save = UiTheme.primaryButton("Save MRI Observations");
        save.addActionListener(e -> saveNotes());

        JButton preview = UiTheme.secondaryButton("Preview Summary");
        preview.addActionListener(e -> {
            Neurologist neuro = (Neurologist) neurologistCombo.getSelectedItem();
            if (neuro != null) {
                neuro.setMriObservations(mriArea.getText().trim());
                summaryArea.setText(neuro.getDiagnosticWorkflow().getDiagnosticSummary());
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
        Neurologist neuro = (Neurologist) neurologistCombo.getSelectedItem();
        if (neuro == null) {
            UiTheme.showError(this, "No neurologist available.");
            return;
        }
        String notes = mriArea.getText().trim();
        if (notes.isBlank()) {
            UiTheme.showError(this, "MRI observations cannot be empty.");
            return;
        }
        neuro.setMriObservations(notes);
        Appointment appt = (Appointment) appointmentCombo.getSelectedItem();
        if (appt != null) {
            appt.setNotes("MRI: " + notes);
        }
        AppContext.getInstance().saveData();
        summaryArea.setText(neuro.getDiagnosticWorkflow().getDiagnosticSummary());
        UiTheme.showInfo(this, "MRI observations saved.");
    }
}
