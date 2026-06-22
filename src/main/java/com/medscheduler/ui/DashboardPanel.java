package com.medscheduler.ui;

import com.medscheduler.AppContext;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class DashboardPanel extends JPanel {

    public static final String SCREEN_ID = "dashboard";

    private final NavigationListener navigationListener;

    public DashboardPanel(NavigationListener navigationListener) {
        this.navigationListener = navigationListener;
        setLayout(new BorderLayout());
        setBackground(UiTheme.BACKGROUND);
        add(UiTheme.createHeader("Dashboard", welcomeMessage()), BorderLayout.NORTH);
        add(buildMenuGrid(), BorderLayout.CENTER);
        add(buildFooter(), BorderLayout.SOUTH);
    }

    private String welcomeMessage() {
        String user = AppContext.getInstance().getLoggedInUser();
        return user != null ? "Welcome, " + user + ". Select a module to continue." : "Welcome to MedScheduler.";
    }

    private JPanel buildMenuGrid() {
        JPanel grid = new JPanel(new MigLayout("insets 20, wrap 3, gap 16", "[grow][grow][grow]", "[]"));
        grid.setBackground(UiTheme.BACKGROUND);

        grid.add(menuCard("Patient Registration", "Register new patients with auto-generated IDs",
                PatientRegistrationPanel.SCREEN_ID));
        grid.add(menuCard("Vital Signs", "Record blood pressure, heart rate, and more",
                VitalSignsPanel.SCREEN_ID));
        grid.add(menuCard("Book Appointment", "Search, book, reschedule, or cancel",
                AppointmentBookingPanel.SCREEN_ID));
        grid.add(menuCard("Doctor Timetable", "Manage weekly schedules and leave",
                TimetablePanel.SCREEN_ID));
        grid.add(menuCard("Cardiology Diagnostics", "ECG notes and cardiac assessments",
                CardiologistDiagnosticPanel.SCREEN_ID));
        grid.add(menuCard("Neurology Diagnostics", "MRI observations and neurological notes",
                NeurologistDiagnosticPanel.SCREEN_ID));
        grid.add(menuCard("History & Reports", "Patient history and daily doctor summaries",
                AppointmentHistoryPanel.SCREEN_ID));

        return grid;
    }

    private JPanel menuCard(String title, String description, String screenId) {
        JPanel card = new JPanel(new MigLayout("insets 16, fill", "[grow]", "[][]10[]"));
        card.setBackground(UiTheme.PANEL_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xE0, 0xE4, 0xEA)),
                new EmptyBorder(4, 4, 4, 4)));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 15f));
        titleLabel.setForeground(UiTheme.TEXT);
        card.add(titleLabel, "growx, wrap");

        JLabel desc = new JLabel("<html><body style='width:200px'>" + description + "</body></html>");
        desc.setForeground(UiTheme.MUTED);
        card.add(desc, "growx, wrap");

        JButton open = UiTheme.primaryButton("Open");
        open.addActionListener(e -> navigationListener.navigateTo(screenId));
        card.add(open, "growx");

        return card;
    }

    private JPanel buildFooter() {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footer.setBackground(UiTheme.BACKGROUND);
        footer.setBorder(new EmptyBorder(8, 16, 16, 16));

        JButton saveButton = UiTheme.secondaryButton("Save All Data");
        saveButton.addActionListener(e -> {
            AppContext.getInstance().saveData();
            UiTheme.showInfo(this, "All data saved to data/*.dat files.");
        });

        JButton logoutButton = UiTheme.secondaryButton("Logout");
        logoutButton.addActionListener(e -> navigationListener.navigateTo(LoginPanel.SCREEN_ID));

        footer.add(saveButton);
        footer.add(logoutButton);
        return footer;
    }
}
