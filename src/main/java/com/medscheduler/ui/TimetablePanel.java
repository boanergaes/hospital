package com.medscheduler.ui;

import com.medscheduler.AppContext;
import com.medscheduler.model.MedicalProfessional;
import com.medscheduler.model.TimeSlot;
import com.medscheduler.util.DateHelper;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;

public class TimetablePanel extends JPanel {

    public static final String SCREEN_ID = "timetable";

    private final NavigationListener navigationListener;
    private final JComboBox<MedicalProfessional> doctorCombo = new JComboBox<>();
    private final JComboBox<DayOfWeek> dayCombo = new JComboBox<>(DayOfWeek.values());
    private final JTextField startField = UiTheme.styleTextField(new JTextField(8));
    private final JTextField endField = UiTheme.styleTextField(new JTextField(8));
    private final JCheckBox availableCheck = new JCheckBox("Available", true);
    private final JTextField noteField = UiTheme.styleTextField(new JTextField(20));
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"Day", "Start", "End", "Status", "Note"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable scheduleTable = new JTable(tableModel);

    public TimetablePanel(NavigationListener navigationListener) {
        this.navigationListener = navigationListener;
        setLayout(new BorderLayout());
        setBackground(UiTheme.BACKGROUND);
        add(UiTheme.createHeader("Medical Professional Timetable",
                "Weekly schedule management — mark availability or leave"), BorderLayout.NORTH);
        add(buildContent(), BorderLayout.CENTER);
        add(buildActions(), BorderLayout.SOUTH);
    }

    public void refreshDoctors() {
        doctorCombo.removeAllItems();
        AppContext.getInstance().getEngine().getAllProfessionals().forEach(doctorCombo::addItem);
        if (doctorCombo.getItemCount() > 0) {
            loadSchedule();
        }
    }

    private JPanel buildContent() {
        JPanel content = new JPanel(new MigLayout("insets 16, fill", "[grow][grow]", "[top][grow]"));
        content.setBackground(UiTheme.BACKGROUND);

        JPanel form = new JPanel(new MigLayout("insets 12, fill", "[100][grow]", "[][][][][][]10[]"));
        form.setBackground(UiTheme.PANEL_BG);
        form.setBorder(UiTheme.titledSectionBorder("Manage Slots"));

        form.add(new JLabel("Doctor:"));
        form.add(doctorCombo, "wrap");
        form.add(new JLabel("Day:"));
        form.add(dayCombo, "wrap");
        form.add(new JLabel("Start (HH:mm):"));
        form.add(startField, "wrap");
        form.add(new JLabel("End (HH:mm):"));
        form.add(endField, "wrap");
        form.add(new JLabel("Status:"));
        form.add(availableCheck, "wrap");
        form.add(new JLabel("Note:"));
        form.add(noteField, "wrap");

        JButton addSlot = UiTheme.primaryButton("Add Slot");
        addSlot.addActionListener(e -> addSlot());
        form.add(addSlot, "skip 1, split 2, gapright 8");

        JButton markLeave = UiTheme.secondaryButton("Mark Leave Block");
        markLeave.addActionListener(e -> markLeave());
        form.add(markLeave, "wrap");

        doctorCombo.addActionListener(e -> loadSchedule());

        content.add(form, "grow");
        content.add(UiTheme.styleScrollPane(new JScrollPane(scheduleTable)), "grow");
        return content;
    }

    private JPanel buildActions() {
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.setBackground(UiTheme.BACKGROUND);

        JButton refresh = UiTheme.secondaryButton("Refresh");
        refresh.addActionListener(e -> loadSchedule());

        JButton back = UiTheme.secondaryButton("Back to Dashboard");
        back.addActionListener(e -> navigationListener.navigateTo(DashboardPanel.SCREEN_ID));

        actions.add(refresh);
        actions.add(back);
        return actions;
    }

    private MedicalProfessional selectedDoctor() {
        return (MedicalProfessional) doctorCombo.getSelectedItem();
    }

    private void loadSchedule() {
        tableModel.setRowCount(0);
        MedicalProfessional doctor = selectedDoctor();
        if (doctor == null) {
            return;
        }
        for (DayOfWeek day : DayOfWeek.values()) {
            for (TimeSlot slot : doctor.getSchedule().getSlotsForDay(day)) {
                tableModel.addRow(new Object[]{
                        DateHelper.dayName(day),
                        slot.getStartTime(),
                        slot.getEndTime(),
                        slot.isAvailable() ? "Available" : "Leave",
                        slot.getNote() != null ? slot.getNote() : ""
                });
            }
        }
    }

    private void addSlot() {
        MedicalProfessional doctor = selectedDoctor();
        if (doctor == null) {
            UiTheme.showError(this, "Select a doctor.");
            return;
        }
        try {
            DayOfWeek day = (DayOfWeek) dayCombo.getSelectedItem();
            LocalTime start = DateHelper.parseTime(startField.getText().trim());
            LocalTime end = DateHelper.parseTime(endField.getText().trim());
            if (!start.isBefore(end)) {
                UiTheme.showError(this, "Start time must be before end time.");
                return;
            }
            TimeSlot slot = new TimeSlot(day, start, end, availableCheck.isSelected());
            slot.setNote(noteField.getText().trim());
            if (doctor.getSchedule().hasConflict(slot)) {
                UiTheme.showError(this, "Time slot conflicts with existing schedule.");
                return;
            }
            doctor.getSchedule().addTimeSlot(slot);
            AppContext.getInstance().saveData();
            loadSchedule();
            UiTheme.showInfo(this, "Time slot added.");
        } catch (DateTimeParseException e) {
            UiTheme.showError(this, "Invalid time format. Use HH:mm.");
        }
    }

    private void markLeave() {
        availableCheck.setSelected(false);
        noteField.setText("Leave");
        addSlot();
    }
}
