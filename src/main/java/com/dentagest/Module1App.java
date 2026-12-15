package com.dentagest;

import com.dentagest.config.ApplicationContext;
import com.dentagest.ui.layout.FenetrePrincipale;
import com.dentagest.ui.contrellers.AuthController;
import com.dentagest.ui.session.ConnexionDialog;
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

    /**
     * Ouvre la session, puis la fenêtre principale (BF-01). Rappelé après « Se déconnecter ».
     * 1. Si un jeton « Se souvenir de moi » valide existe sur ce poste, la session s'ouvre directement.
     * 2. Sinon, l'écran de connexion demande le login et le mot de passe.
     */
    private static void demarrerSession(ApplicationContext contexte) {
        AuthController auth = contexte.getAuthController();
        if (!auth.reconnecterAutomatiquement()) {
            ConnexionDialog connexion = new ConnexionDialog(auth);
            connexion.setVisible(true);
            if (!connexion.estSessionOuverte()) {
                System.exit(0); // fenêtre fermée sans se connecter
                return;
            }
        }
        new FenetrePrincipale(contexte, () -> {
            auth.deconnecter();
            demarrerSession(contexte);
        }).setVisible(true);
    }
}
