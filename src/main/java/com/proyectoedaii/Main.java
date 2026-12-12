package com.proyectoedaii;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public final class Main {
    private Main() {}

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
                UIManager.put("control", new java.awt.Color(24, 35, 54));
                UIManager.put("Panel.background", new java.awt.Color(24, 35, 54));
                UIManager.put("Button.background", new java.awt.Color(39, 54, 77));
                UIManager.put("Button.foreground", new java.awt.Color(235, 241, 250));
                UIManager.put("TabbedPane.background", new java.awt.Color(24, 35, 54));
                UIManager.put("TabbedPane.foreground", new java.awt.Color(235, 241, 250));
                UIManager.put("Table.background", new java.awt.Color(24, 35, 54));
                UIManager.put("Table.foreground", new java.awt.Color(235, 241, 250));
            } catch (Exception ignored) {
                try {
                    UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
                } catch (Exception ignoredAgain) {
                }
            }
            new MainFrame().setVisible(true);
        });
    }
}
