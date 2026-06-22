package com.medscheduler.ui;

import com.medscheduler.AppContext;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.HashMap;
import java.util.Map;

public class MedSchedulerFrame extends JFrame implements NavigationListener {

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cardPanel = new JPanel(cardLayout);
    private final Map<String, JPanel> screens = new HashMap<>();

    private PatientRegistrationPanel patientRegistrationPanel;
    private VitalSignsPanel vitalSignsPanel;
    private AppointmentBookingPanel appointmentBookingPanel;
    private TimetablePanel timetablePanel;
    private CardiologistDiagnosticPanel cardiologistDiagnosticPanel;
    private NeurologistDiagnosticPanel neurologistDiagnosticPanel;
    private AppointmentHistoryPanel appointmentHistoryPanel;

    public MedSchedulerFrame() {
        super("MedScheduler — Hospital Appointment Scheduler");
        UiTheme.applyGlobalFont();
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setMinimumSize(new Dimension(1100, 720));
        setLocationRelativeTo(null);

        buildScreens();
        setContentPane(cardPanel);
        navigateTo(LoginPanel.SCREEN_ID);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                AppContext.getInstance().saveData();
                dispose();
                System.exit(0);
            }
        });
    }

    private void buildScreens() {
        registerScreen(new LoginPanel(this));
        registerScreen(new DashboardPanel(this));

        patientRegistrationPanel = new PatientRegistrationPanel(this);
        registerScreen(patientRegistrationPanel);

        vitalSignsPanel = new VitalSignsPanel(this);
        registerScreen(vitalSignsPanel);

        appointmentBookingPanel = new AppointmentBookingPanel(this);
        registerScreen(appointmentBookingPanel);

        timetablePanel = new TimetablePanel(this);
        registerScreen(timetablePanel);

        cardiologistDiagnosticPanel = new CardiologistDiagnosticPanel(this);
        registerScreen(cardiologistDiagnosticPanel);

        neurologistDiagnosticPanel = new NeurologistDiagnosticPanel(this);
        registerScreen(neurologistDiagnosticPanel);

        appointmentHistoryPanel = new AppointmentHistoryPanel(this);
        registerScreen(appointmentHistoryPanel);
    }

    private void registerScreen(JPanel panel) {
        String id;
        if (panel instanceof LoginPanel) {
            id = LoginPanel.SCREEN_ID;
        } else if (panel instanceof DashboardPanel) {
            id = DashboardPanel.SCREEN_ID;
        } else if (panel instanceof PatientRegistrationPanel) {
            id = PatientRegistrationPanel.SCREEN_ID;
        } else if (panel instanceof VitalSignsPanel) {
            id = VitalSignsPanel.SCREEN_ID;
        } else if (panel instanceof AppointmentBookingPanel) {
            id = AppointmentBookingPanel.SCREEN_ID;
        } else if (panel instanceof TimetablePanel) {
            id = TimetablePanel.SCREEN_ID;
        } else if (panel instanceof CardiologistDiagnosticPanel) {
            id = CardiologistDiagnosticPanel.SCREEN_ID;
        } else if (panel instanceof NeurologistDiagnosticPanel) {
            id = NeurologistDiagnosticPanel.SCREEN_ID;
        } else if (panel instanceof AppointmentHistoryPanel) {
            id = AppointmentHistoryPanel.SCREEN_ID;
        } else {
            id = panel.getClass().getSimpleName();
        }
        screens.put(id, panel);
        cardPanel.add(panel, id);
    }

    @Override
    public void navigateTo(String screenId) {
        refreshScreenData(screenId);
        cardLayout.show(cardPanel, screenId);
    }

    private void refreshScreenData(String screenId) {
        switch (screenId) {
            case VitalSignsPanel.SCREEN_ID -> vitalSignsPanel.refreshPatients();
            case AppointmentBookingPanel.SCREEN_ID -> appointmentBookingPanel.refreshData();
            case TimetablePanel.SCREEN_ID -> timetablePanel.refreshDoctors();
            case CardiologistDiagnosticPanel.SCREEN_ID -> cardiologistDiagnosticPanel.refreshData();
            case NeurologistDiagnosticPanel.SCREEN_ID -> neurologistDiagnosticPanel.refreshData();
            case AppointmentHistoryPanel.SCREEN_ID -> appointmentHistoryPanel.refreshData();
            default -> { }
        }
    }
}
