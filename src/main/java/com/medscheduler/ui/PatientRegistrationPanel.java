package com.medscheduler.ui;

import com.medscheduler.AppContext;
import com.medscheduler.model.Patient;
import com.medscheduler.util.DateHelper;
import com.medscheduler.util.IdGenerator;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class PatientRegistrationPanel extends JPanel {

    public static final String SCREEN_ID = "patient-registration";

    private final NavigationListener navigationListener;
    private final JTextField patientIdField = UiTheme.styleTextField(new JTextField(20));
    private final JTextField firstNameField = UiTheme.styleTextField(new JTextField(20));
    private final JTextField lastNameField = UiTheme.styleTextField(new JTextField(20));
    private final JTextField dobField = UiTheme.styleTextField(new JTextField(20));
    private final JComboBox<String> genderCombo = new JComboBox<>(new String[]{"Male", "Female", "Other", "Prefer not to say"});
    private final JTextField phoneField = UiTheme.styleTextField(new JTextField(20));
    private final JTextField emailField = UiTheme.styleTextField(new JTextField(20));
    private final JTextField addressField = UiTheme.styleTextField(new JTextField(30));
    private final JTextField emergencyField = UiTheme.styleTextField(new JTextField(20));
    private final JTextArea historyArea = UiTheme.styleTextArea(new JTextArea(5, 30));
    private final DefaultListModel<String> historyModel = new DefaultListModel<>();
    private final JList<String> historyList = new JList<>(historyModel);

    public PatientRegistrationPanel(NavigationListener navigationListener) {
        this.navigationListener = navigationListener;
        setLayout(new BorderLayout());
        setBackground(UiTheme.BACKGROUND);
        add(UiTheme.createHeader("Patient Registration", "Register demographics and contact details"), BorderLayout.NORTH);
        add(buildScrollableForm(), BorderLayout.CENTER);
        add(buildActions(), BorderLayout.SOUTH);
        generateNewId();
    }

    private JPanel buildForm() {
        JPanel form = new JPanel(new MigLayout("insets 20, fill", "[150][grow,fill]", "[][][][][][][][][][]"));
        form.setBackground(UiTheme.PANEL_BG);
        form.setBorder(UiTheme.titledSectionBorder("Patient Details"));

        patientIdField.setEditable(false);
        patientIdField.setBackground(UiTheme.SURFACE_ALT);

        form.add(new JLabel("Patient ID:"));
        form.add(patientIdField, "wrap");
        form.add(new JLabel("First Name:*"));
        form.add(firstNameField, "wrap");
        form.add(new JLabel("Last Name:*"));
        form.add(lastNameField, "wrap");
        form.add(new JLabel("Date of Birth (yyyy-MM-dd):*"));
        form.add(dobField, "wrap");
        form.add(new JLabel("Gender:"));
        form.add(genderCombo, "wrap");
        form.add(new JLabel("Phone:"));
        form.add(phoneField, "wrap");
        form.add(new JLabel("Email:"));
        form.add(emailField, "wrap");
        form.add(new JLabel("Address:"));
        form.add(addressField, "wrap");
        form.add(new JLabel("Emergency Contact:"));
        form.add(emergencyField, "wrap");
        form.add(new JLabel("Medical History:"), "top");
        form.add(new JScrollPane(historyArea), "grow, wrap");
        form.add(new JLabel("Recorded Entries:"), "top");
        form.add(new JScrollPane(historyList), "grow");

        return form;
    }

    private JComponent buildScrollableForm() {
        return UiTheme.styleScrollPane(new JScrollPane(buildForm()));
    }

    private JPanel buildActions() {
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.setBackground(UiTheme.BACKGROUND);

        JButton generateId = UiTheme.secondaryButton("Generate New ID");
        generateId.addActionListener(e -> generateNewId());

        JButton addHistory = UiTheme.secondaryButton("Add History Entry");
        addHistory.addActionListener(e -> addHistoryEntry());

        JButton register = UiTheme.primaryButton("Register Patient");
        register.addActionListener(e -> registerPatient());

        JButton back = UiTheme.secondaryButton("Back to Dashboard");
        back.addActionListener(e -> navigationListener.navigateTo(DashboardPanel.SCREEN_ID));

        actions.add(generateId);
        actions.add(addHistory);
        actions.add(register);
        actions.add(back);
        return actions;
    }

    private void generateNewId() {
        patientIdField.setText(IdGenerator.generatePatientId());
    }

    private void addHistoryEntry() {
        String entry = historyArea.getText().trim();
        if (!entry.isBlank()) {
            historyModel.addElement(entry);
            historyArea.setText("");
        }
    }

    private void registerPatient() {
        String firstName = firstNameField.getText().trim();
        String lastName = lastNameField.getText().trim();
        if (firstName.isBlank() || lastName.isBlank()) {
            UiTheme.showError(this, "First and last name are required.");
            return;
        }

        LocalDate dob;
        try {
            dob = DateHelper.parseDate(dobField.getText().trim());
        } catch (DateTimeParseException ex) {
            UiTheme.showError(this, "Invalid date of birth. Use yyyy-MM-dd format.");
            return;
        }

        Patient patient = new Patient(firstName, lastName, dob, patientIdField.getText().trim());
        patient.setGender((String) genderCombo.getSelectedItem());
        patient.setPhone(phoneField.getText().trim());
        patient.setEmail(emailField.getText().trim());
        patient.setAddress(addressField.getText().trim());
        patient.setEmergencyContact(emergencyField.getText().trim());
        for (int i = 0; i < historyModel.size(); i++) {
            patient.addMedicalHistoryEntry(historyModel.get(i));
        }

        AppContext.getInstance().getEngine().registerPatient(patient);
        AppContext.getInstance().saveData();
        UiTheme.showInfo(this, "Patient registered: " + patient);
        clearForm();
        generateNewId();
    }

    private void clearForm() {
        firstNameField.setText("");
        lastNameField.setText("");
        dobField.setText("");
        phoneField.setText("");
        emailField.setText("");
        addressField.setText("");
        emergencyField.setText("");
        historyArea.setText("");
        historyModel.clear();
    }
}
