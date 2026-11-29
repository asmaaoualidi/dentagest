package com.dentagest.ui.theme;

import java.awt.Component;
import javax.swing.JOptionPane;

/** Boîtes de dialogue communes (confirmation, information, erreur). */
public final class Messages {

    private Messages() {
    }

    public static void information(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "DentaGest", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void erreur(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "DentaGest — erreur", JOptionPane.ERROR_MESSAGE);
    }

    public static boolean confirmer(Component parent, String question) {
        int reponse = JOptionPane.showConfirmDialog(parent, question, "DentaGest — confirmation",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        return reponse == JOptionPane.YES_OPTION;
    }
}
