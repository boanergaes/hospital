package com.medscheduler.ui;

import com.medscheduler.AppContext;
import com.medscheduler.model.Appointment;
import com.medscheduler.model.Department;
import com.medscheduler.model.MedicalProfessional;
import com.medscheduler.model.Patient;
import com.medscheduler.util.DateHelper;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;

public class AppointmentBookingPanel extends JPanel {

    public static final String SCREEN_ID = "appointment-booking";

    private final NavigationListener navigationListener;
    private final JTextField dateField = UiTheme.styleTextField(new JTextField(12));
    private final JComboBox<Department> departmentCombo = new JComboBox<>(Department.values());
    private final JComboBox<MedicalProfessional> specialistCombo = new JComboBox<>();
    private final JComboBox<Patient> patientCombo = new JComboBox<>();
    private final JTextField bookTimeField = UiTheme.styleTextField(new JTextField(8));
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"Date", "Time", "Patient", "Doctor", "Department", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable resultsTable = new JTable(tableModel);
    private final DefaultListModel<String> slotsModel = new DefaultListModel<>();
    private final JList<String> slotsList = new JList<>(slotsModel);

    public AppointmentBookingPanel(NavigationListener navigationListener) {
        this.navigationListener = navigationListener;
        setLayout(new BorderLayout());
        setBackground(UiTheme.BACKGROUND);
        add(UiTheme.createHeader("Appointment Booking",
                "Search by date, department, or specialist — book, reschedule, or cancel"), BorderLayout.NORTH);
        add(buildContent(), BorderLayout.CENTER);
        add(buildActions(), BorderLayout.SOUTH);

        departmentCombo.addActionListener(e -> refreshSpecialists());
        dateField.setText(DateHelper.formatDate(LocalDate.now()));
    }

    public void refreshData() {
        patientCombo.removeAllItems();
        AppContext.getInstance().getEngine().getAllPatients().forEach(patientCombo::addItem);
        refreshSpecialists();
        searchAppointments();
    }

    private void refreshSpecialists() {
        specialistCombo.removeAllItems();
        Department dept = (Department) departmentCombo.getSelectedItem();
        List<MedicalProfessional> list = dept == null
                ? AppContext.getInstance().getEngine().getAllProfessionals()
                : AppContext.getInstance().getEngine().getProfessionalsByDepartment(dept);
        list.forEach(specialistCombo::addItem);
    }

    private JPanel buildContent() {
        JPanel content = new JPanel(new MigLayout("insets 16, fill", "[grow][grow]", "[top][grow]"));
        content.setBackground(UiTheme.BACKGROUND);

        JPanel searchPanel = new JPanel(new MigLayout("insets 12, fill", "[100][grow]", "[][][][]10[]"));
        searchPanel.setBackground(UiTheme.PANEL_BG);
        searchPanel.setBorder(UiTheme.titledSectionBorder("Search & Book"));

        searchPanel.add(new JLabel("Date:"));
        searchPanel.add(dateField, "wrap");
        searchPanel.add(new JLabel("Department:"));
        searchPanel.add(departmentCombo, "wrap");
        searchPanel.add(new JLabel("Specialist:"));
        searchPanel.add(specialistCombo, "wrap");
        searchPanel.add(new JLabel("Patient:*"));
        searchPanel.add(patientCombo, "wrap");
        searchPanel.add(new JLabel("Time (HH:mm):*"));
        searchPanel.add(bookTimeField, "wrap");

        JButton searchBtn = UiTheme.secondaryButton("Search");
        searchBtn.addActionListener(e -> searchAppointments());
        searchPanel.add(searchBtn, "skip 1, split 2, gapright 8");

        JButton slotsBtn = UiTheme.secondaryButton("Show Available Slots");
        slotsBtn.addActionListener(e -> showAvailableSlots());
        searchPanel.add(slotsBtn, "wrap");

        searchPanel.add(new JLabel("Available Slots:"), "top");
        searchPanel.add(UiTheme.styleScrollPane(new JScrollPane(slotsList)), "grow, height 120");

        slotsList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && slotsList.getSelectedValue() != null) {
                bookTimeField.setText(slotsList.getSelectedValue());
            }
        });

        content.add(searchPanel, "grow");
        content.add(UiTheme.styleScrollPane(new JScrollPane(resultsTable)), "grow");

        return content;
    }

    private JPanel buildActions() {
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.setBackground(UiTheme.BACKGROUND);

        JButton book = UiTheme.primaryButton("Book Appointment");
        book.addActionListener(e -> bookAppointment());

        JButton reschedule = UiTheme.secondaryButton("Reschedule Selected");
        reschedule.addActionListener(e -> rescheduleSelected());

        JButton cancel = UiTheme.secondaryButton("Cancel Selected");
        cancel.addActionListener(e -> cancelSelected());

        JButton back = UiTheme.secondaryButton("Back to Dashboard");
        back.addActionListener(e -> navigationListener.navigateTo(DashboardPanel.SCREEN_ID));

        actions.add(book);
        actions.add(reschedule);
        actions.add(cancel);
        actions.add(back);
        return actions;
    }

    private LocalDate parseSearchDate() {
        try {
            return DateHelper.parseDate(dateField.getText().trim());
        } catch (DateTimeParseException e) {
            UiTheme.showError(this, "Invalid date format. Use yyyy-MM-dd.");
            return null;
        }
    }

    private void searchAppointments() {
        LocalDate date = parseSearchDate();
        if (date == null) {
            return;
        }
        Department dept = (Department) departmentCombo.getSelectedItem();
        MedicalProfessional specialist = (MedicalProfessional) specialistCombo.getSelectedItem();

        tableModel.setRowCount(0);
        List<Appointment> results = AppContext.getInstance().getEngine()
                .searchAppointments(date, dept, specialist);
        for (Appointment a : results) {
            tableModel.addRow(new Object[]{
                    a.getDate(),
                    a.getTime(),
                    a.getPatient() != null ? a.getPatient().getFullName() : "-",
                    a.getDoctor() != null ? a.getDoctor().getFullName() : "-",
                    a.getDoctor() != null ? a.getDoctor().getDepartment() : "-",
                    a.getStatus()
            });
        }
    }

    private void showAvailableSlots() {
        LocalDate date = parseSearchDate();
        MedicalProfessional doctor = (MedicalProfessional) specialistCombo.getSelectedItem();
        if (date == null || doctor == null) {
            UiTheme.showError(this, "Select a valid date and specialist.");
            return;
        }
        slotsModel.clear();
        AppContext.getInstance().getEngine().getAvailableSlots(doctor, date)
                .forEach(t -> slotsModel.addElement(DateHelper.formatTime(t)));
    }

    private void bookAppointment() {
        LocalDate date = parseSearchDate();
        if (date == null) {
            return;
        }
        Patient patient = (Patient) patientCombo.getSelectedItem();
        MedicalProfessional doctor = (MedicalProfessional) specialistCombo.getSelectedItem();
        if (patient == null || doctor == null) {
            UiTheme.showError(this, "Select both patient and specialist.");
            return;
        }

        LocalTime time;
        try {
            time = DateHelper.parseTime(bookTimeField.getText().trim());
        } catch (DateTimeParseException e) {
            UiTheme.showError(this, "Invalid time format. Use HH:mm.");
            return;
        }

        Appointment appointment = new Appointment(date, time, doctor, patient);
        List<String> errors = AppContext.getInstance().getEngine().bookAppointment(appointment);
        if (!errors.isEmpty()) {
            UiTheme.showError(this, String.join("\n", errors));
            return;
        }

        AppContext.getInstance().saveData();
        UiTheme.showInfo(this, "Appointment booked successfully.");
        searchAppointments();
    }

    private Appointment getSelectedAppointment() {
        int row = resultsTable.getSelectedRow();
        if (row < 0) {
            UiTheme.showError(this, "Select an appointment from the table.");
            return null;
        }
        LocalDate date = (LocalDate) tableModel.getValueAt(row, 0);
        LocalTime time = (LocalTime) tableModel.getValueAt(row, 1);
        return AppContext.getInstance().getEngine().getAllAppointments().stream()
                .filter(a -> a.getDate().equals(date) && a.getTime().equals(time))
                .findFirst().orElse(null);
    }

    private void rescheduleSelected() {
        Appointment selected = getSelectedAppointment();
        if (selected == null) {
            return;
        }

        String newDateStr = JOptionPane.showInputDialog(this, "New date (yyyy-MM-dd):",
                DateHelper.formatDate(selected.getDate()));
        String newTimeStr = JOptionPane.showInputDialog(this, "New time (HH:mm):",
                DateHelper.formatTime(selected.getTime()));
        if (newDateStr == null || newTimeStr == null) {
            return;
        }

        try {
            LocalDate newDate = DateHelper.parseDate(newDateStr.trim());
            LocalTime newTime = DateHelper.parseTime(newTimeStr.trim());
            List<String> errors = AppContext.getInstance().getEngine()
                    .rescheduleAppointment(selected, newDate, newTime);
            if (!errors.isEmpty()) {
                UiTheme.showError(this, String.join("\n", errors));
                return;
            }
            AppContext.getInstance().saveData();
            UiTheme.showInfo(this, "Appointment rescheduled.");
            searchAppointments();
        } catch (DateTimeParseException e) {
            UiTheme.showError(this, "Invalid date or time format.");
        }
    }

    private void cancelSelected() {
        Appointment selected = getSelectedAppointment();
        if (selected == null) {
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Cancel appointment for " + selected.getPatient().getFullName() + "?",
                "Confirm Cancel", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            AppContext.getInstance().getEngine().cancelAppointment(selected);
            AppContext.getInstance().saveData();
            UiTheme.showInfo(this, "Appointment cancelled.");
            searchAppointments();
        }
    }
}
