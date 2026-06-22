package com.medscheduler;

import com.medscheduler.ui.MedSchedulerFrame;

import javax.swing.*;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }
            MedSchedulerFrame frame = new MedSchedulerFrame();
            frame.setSize(1200, 800);
            frame.setVisible(true);
        });
    }
}
