package com.dentagest;

import com.dentagest.config.ApplicationContext;
import com.dentagest.ui.layout.FenetrePrincipale;
import com.dentagest.ui.session.ChoixProfilDialog;
import com.dentagest.ui.theme.Messages;
import com.dentagest.ui.theme.Theme;
import javax.swing.SwingUtilities;

/**
 * Point d'entrée du module 1 (Utilisateurs, cabinet et patients) : « simulation isolée » demandée par les
 * consignes. À lancer depuis IntelliJ (clic droit → Run 'Module1App.main()').
 *
 * Avant : exécuter src/main/resources/db/schema.sql et vérifier application.properties.
 */
public class Module1App {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Theme.installer();
            ApplicationContext contexte;
            try {
                contexte = ApplicationContext.getInstance();
            } catch (IllegalStateException e) {
                Messages.erreur(null, e.getMessage());
                System.exit(1);
                return;
            }
            demarrerSession(contexte);
        });
    }

    /** Choix du profil simulé, puis ouverture de la fenêtre principale. Rappelé par « Changer de profil ». */
    private static void demarrerSession(ApplicationContext contexte) {
        ChoixProfilDialog choix = new ChoixProfilDialog(contexte.getUtilisateurController());
        choix.setVisible(true);
        if (!choix.estSessionOuverte()) {
            System.exit(0);
            return;
        }
        new FenetrePrincipale(contexte, () -> demarrerSession(contexte)).setVisible(true);
    }
}
