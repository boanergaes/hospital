package com.medscheduler.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.Border;
import java.awt.*;

public final class UiTheme {

    public static final Color PRIMARY = new Color(0x1F, 0x6F, 0xD8);
    public static final Color PRIMARY_DARK = new Color(0x16, 0x54, 0xA8);
    public static final Color BACKGROUND = new Color(0xF3, 0xF6, 0xFB);
    public static final Color PANEL_BG = Color.WHITE;
    public static final Color SURFACE_ALT = new Color(0xF8, 0xFA, 0xFD);
    public static final Color BORDER = new Color(0xD9, 0xE1, 0xEA);
    public static final Color TEXT = new Color(0x1E, 0x24, 0x2E);
    public static final Color MUTED = new Color(0x63, 0x6E, 0x7F);
    public static final Color SUCCESS = new Color(0x0F, 0x9D, 0x58);
    public static final Color ERROR = new Color(0xD9, 0x30, 0x25);
    public static final Color WARNING = new Color(0xD7, 0x8B, 0x00);

    private UiTheme() {
    }

    public static void applyGlobalFont() {
        Font base = new Font("Segoe UI", Font.PLAIN, 13);
        UIManager.put("control", BACKGROUND);
        UIManager.put("info", PANEL_BG);
        UIManager.put("nimbusBase", PRIMARY);
        UIManager.put("nimbusBlueGrey", BORDER);
        UIManager.put("text", TEXT);
        UIManager.put("Button.background", PRIMARY);
        UIManager.put("Button.foreground", Color.BLACK);
        UIManager.put("Button.select", PRIMARY_DARK);
        UIManager.put("Button.focus", PRIMARY_DARK);
        UIManager.put("Button.margin", new Insets(8, 16, 8, 16));
        UIManager.put("Label.foreground", TEXT);
        UIManager.put("Button.font", base);
        UIManager.put("Label.font", base);
        UIManager.put("TextField.font", base);
        UIManager.put("TextArea.font", base);
        UIManager.put("ComboBox.font", base);
        UIManager.put("Table.font", base);
        UIManager.put("TextField.background", PANEL_BG);
        UIManager.put("TextField.foreground", TEXT);
        UIManager.put("TextField.caretForeground", TEXT);
        UIManager.put("TextField.selectionBackground", PRIMARY);
        UIManager.put("TextField.selectionForeground", Color.WHITE);
        UIManager.put("TextArea.background", PANEL_BG);
        UIManager.put("TextArea.foreground", TEXT);
        UIManager.put("TextArea.caretForeground", TEXT);
        UIManager.put("TextArea.selectionBackground", PRIMARY);
        UIManager.put("TextArea.selectionForeground", Color.WHITE);
        UIManager.put("ComboBox.background", PANEL_BG);
        UIManager.put("ComboBox.foreground", TEXT);
        UIManager.put("Table.background", PANEL_BG);
        UIManager.put("Table.foreground", TEXT);
        UIManager.put("Table.gridColor", BORDER);
        UIManager.put("Table.selectionBackground", PRIMARY);
        UIManager.put("Table.selectionForeground", Color.WHITE);
        UIManager.put("ScrollPane.background", BACKGROUND);
        UIManager.put("Viewport.background", BACKGROUND);
        UIManager.put("Panel.background", BACKGROUND);
        UIManager.put("OptionPane.messageForeground", TEXT);
        UIManager.put("TitledBorder.font", base.deriveFont(Font.BOLD, 13f));
    }

    public static JPanel createHeader(String title, String subtitle) {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(PANEL_BG);
        header.setBorder(new EmptyBorder(18, 22, 16, 22));
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 24f));
        titleLabel.setForeground(TEXT);
        header.add(titleLabel, BorderLayout.NORTH);
        if (subtitle != null && !subtitle.isBlank()) {
            JLabel sub = new JLabel(subtitle);
            sub.setForeground(MUTED);
            sub.setBorder(new EmptyBorder(6, 0, 0, 0));
            header.add(sub, BorderLayout.CENTER);
        }
        return header;
    }

    public static JButton primaryButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(PRIMARY);
        button.setForeground(Color.BLACK);
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(PRIMARY_DARK),
                new EmptyBorder(8, 16, 8, 16)));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    public static JButton secondaryButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(PANEL_BG);
        button.setForeground(Color.BLACK);
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(8, 16, 8, 16)));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    public static JTextField styleTextField(JTextField field) {
        field.setBackground(PANEL_BG);
        field.setForeground(TEXT);
        field.setCaretColor(TEXT);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(6, 10, 6, 10)));
        return field;
    }

    public static JTextArea styleTextArea(JTextArea area) {
        area.setBackground(PANEL_BG);
        area.setForeground(TEXT);
        area.setCaretColor(TEXT);
        area.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(8, 10, 8, 10)));
        return area;
    }

    public static JScrollPane styleScrollPane(JScrollPane scrollPane) {
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER));
        scrollPane.getViewport().setBackground(PANEL_BG);
        return scrollPane;
    }

    public static Border titledSectionBorder(String title) {
        return BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(BORDER),
                title);
    }

    public static void showError(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void showInfo(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "MedScheduler", JOptionPane.INFORMATION_MESSAGE);
    }
}
