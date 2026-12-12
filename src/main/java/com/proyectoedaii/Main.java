package com.proyectoedaii;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public final class Main {
    private Main() {}

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // Mantener el tema predeterminado si el sistema no tiene un tema compatible.
            }
            new MainFrame().setVisible(true);
        });
    }
}
