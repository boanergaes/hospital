package com.medscheduler.ui;

import com.medscheduler.AppContext;
import com.medscheduler.model.Patient;
import com.medscheduler.model.VitalSigns;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class VitalSignsPanel extends JPanel {

    public static final String SCREEN_ID = "vital-signs";

    private final NavigationListener navigationListener;
    private final JComboBox<Patient> patientCombo = new JComboBox<>();
    private final JTextField systolicField = UiTheme.styleTextField(new JTextField(8));
    private final JTextField diastolicField = UiTheme.styleTextField(new JTextField(8));
    private final JTextField heartRateField = UiTheme.styleTextField(new JTextField(8));
    private final JTextField temperatureField = UiTheme.styleTextField(new JTextField(8));
    private final JTextField weightField = UiTheme.styleTextField(new JTextField(8));
    private final JTextField heightField = UiTheme.styleTextField(new JTextField(8));
    private final JTextArea notesArea = UiTheme.styleTextArea(new JTextArea(3, 30));
    private final DefaultListModel<String> historyModel = new DefaultListModel<>();
    private final JList<String> historyList = new JList<>(historyModel);

    public VitalSignsPanel(NavigationListener navigationListener) {
        this.navigationListener = navigationListener;
        setLayout(new BorderLayout());
        setBackground(UiTheme.BACKGROUND);
        add(UiTheme.createHeader("Vital Signs Recording",
                "Record blood pressure, heart rate, temperature, weight, and height"), BorderLayout.NORTH);
        add(buildForm(), BorderLayout.CENTER);
        add(buildActions(), BorderLayout.SOUTH);
    }

    public void refreshPatients() {
        patientCombo.removeAllItems();
        List<Patient> patients = AppContext.getInstance().getEngine().getAllPatients();
        for (Patient p : patients) {
            patientCombo.addItem(p);
        }
        if (patients.isEmpty()) {
            patientCombo.addItem(null);
        }
    }

    private JPanel buildForm() {
        JPanel form = new JPanel(new MigLayout("insets 20, fill", "[160][grow,fill]", "[][][][][][][][]"));
        form.setBackground(UiTheme.PANEL_BG);
        form.setBorder(UiTheme.titledSectionBorder("Vitals Entry"));

        form.add(new JLabel("Select Patient:*"));
        form.add(patientCombo, "wrap");
        form.add(new JLabel("Systolic BP (mmHg):*"));
        form.add(systolicField, "wrap");
        form.add(new JLabel("Diastolic BP (mmHg):*"));
        form.add(diastolicField, "wrap");
        form.add(new JLabel("Heart Rate (bpm):*"));
        form.add(heartRateField, "wrap");
        form.add(new JLabel("Temperature (°C):*"));
        form.add(temperatureField, "wrap");
        form.add(new JLabel("Weight (kg):"));
        form.add(weightField, "wrap");
        form.add(new JLabel("Height (cm):"));
        form.add(heightField, "wrap");
        form.add(new JLabel("Notes:"), "top");
        form.add(UiTheme.styleScrollPane(new JScrollPane(notesArea)), "grow, wrap");
        form.add(new JLabel("Previous Readings:"), "top");
        form.add(UiTheme.styleScrollPane(new JScrollPane(historyList)), "grow");

        patientCombo.addActionListener(e -> loadPatientHistory());

        return form;
    }

    private void loadPatientHistory() {
        historyModel.clear();
        Patient selected = (Patient) patientCombo.getSelectedItem();
        if (selected == null) {
            return;
        }
        selected.getVitalSignsHistory().forEach(v ->
                historyModel.addElement(String.format("%s - %s, HR %d, Temp %.1f°C, BMI %.1f",
                        v.getRecordedAt(), v.getBloodPressureDisplay(), v.getHeartRate(),
                        v.getTemperatureCelsius(), v.getBmi())));
    }

    private JPanel buildActions() {
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.setBackground(UiTheme.BACKGROUND);

        JButton save = UiTheme.primaryButton("Save Vital Signs");
        save.addActionListener(e -> saveVitalSigns());

        JButton back = UiTheme.secondaryButton("Back to Dashboard");
        back.addActionListener(e -> navigationListener.navigateTo(DashboardPanel.SCREEN_ID));

        actions.add(save);
        actions.add(back);
        return actions;
    }

    private void saveVitalSigns() {
        Patient patient = (Patient) patientCombo.getSelectedItem();
        if (patient == null) {
            UiTheme.showError(this, "Please register a patient first.");
            return;
        }

        try {
            int systolic = Integer.parseInt(systolicField.getText().trim());
            int diastolic = Integer.parseInt(diastolicField.getText().trim());
            int heartRate = Integer.parseInt(heartRateField.getText().trim());
            double temperature = Double.parseDouble(temperatureField.getText().trim());
            double weight = weightField.getText().isBlank() ? 0 : Double.parseDouble(weightField.getText().trim());
            double height = heightField.getText().isBlank() ? 0 : Double.parseDouble(heightField.getText().trim());

            VitalSigns vitalSigns = new VitalSigns(patient.getPatientId(), systolic, diastolic,
                    heartRate, temperature, weight, height);
            vitalSigns.setNotes(notesArea.getText().trim());

            AppContext.getInstance().getEngine().recordVitalSigns(patient.getPatientId(), vitalSigns);
            AppContext.getInstance().saveData();
            UiTheme.showInfo(this, "Vital signs recorded for " + patient.getFullName());
            clearFields();
            loadPatientHistory();
        } catch (NumberFormatException ex) {
            UiTheme.showError(this, "Please enter valid numeric values for vital signs.");
        }
    }

    private void clearFields() {
        systolicField.setText("");
        diastolicField.setText("");
        heartRateField.setText("");
        temperatureField.setText("");
        weightField.setText("");
        heightField.setText("");
        notesArea.setText("");
    }
}
