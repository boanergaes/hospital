package com.medscheduler.ui;

import com.medscheduler.AppContext;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class LoginPanel extends JPanel {

    public static final String SCREEN_ID = "login";

    private final NavigationListener navigationListener;
    private final JTextField usernameField = UiTheme.styleTextField(new JTextField(20));
    private final JPasswordField passwordField = (JPasswordField) UiTheme.styleTextField(new JPasswordField(20));

    public LoginPanel(NavigationListener navigationListener) {
        this.navigationListener = navigationListener;
        setLayout(new MigLayout("fill, insets 40", "[grow,center]", "[grow,center]"));
        setBackground(UiTheme.BACKGROUND);
        add(buildLoginCard(), "growx, aligny center");
    }

    private JPanel buildLoginCard() {
        JPanel card = new JPanel(new MigLayout("insets 30", "[grow,fill]", "[][][][]20[]"));
        card.setBackground(UiTheme.PANEL_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UiTheme.BORDER),
                new EmptyBorder(10, 10, 10, 10)));

        JLabel logo = new JLabel("MedScheduler", SwingConstants.CENTER);
        logo.setFont(logo.getFont().deriveFont(Font.BOLD, 28f));
        logo.setForeground(UiTheme.PRIMARY);
        card.add(logo, "span, growx, wrap");

        JLabel tagline = new JLabel("Hospital Patient & Clinic Appointment Scheduler",
                SwingConstants.CENTER);
        tagline.setForeground(UiTheme.MUTED);
        card.add(tagline, "span, growx, wrap 20");

        card.add(new JLabel("Username:"), "wrap");
        card.add(usernameField, "growx, wrap");
        card.add(new JLabel("Password:"), "wrap");
        card.add(passwordField, "growx, wrap");

        JLabel hint = new JLabel("Demo: admin / admin123  or  staff / staff123");
        hint.setForeground(UiTheme.MUTED);
        hint.setFont(hint.getFont().deriveFont(Font.ITALIC, 11f));
        card.add(hint, "span, wrap");

        JButton loginButton = UiTheme.primaryButton("Sign In");
        loginButton.addActionListener(e -> attemptLogin());
        card.add(loginButton, "span, growx, split 2, gapright 10");
        card.add(UiTheme.secondaryButton("Exit"), "growx");

        passwordField.addActionListener(e -> attemptLogin());

        return card;
    }

    private void attemptLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            UiTheme.showError(this, "Please enter username and password.");
            return;
        }

        if (("admin".equals(username) && "admin123".equals(password))
                || ("staff".equals(username) && "staff123".equals(password))) {
            AppContext.getInstance().setLoggedInUser(username);
            usernameField.setText("");
            passwordField.setText("");
            navigationListener.navigateTo(DashboardPanel.SCREEN_ID);
        } else {
            UiTheme.showError(this, "Invalid credentials. Use admin/admin123 or staff/staff123.");
        }
    }
}
