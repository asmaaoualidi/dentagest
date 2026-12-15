package com.dentagest.ui.session;

import com.dentagest.ui.contrellers.AuthController;
import com.dentagest.ui.contrellers.Resultat;
import com.dentagest.ui.theme.BoutonArrondi;
import com.dentagest.ui.theme.Formulaire;
import com.dentagest.ui.theme.Messages;
import com.dentagest.ui.theme.Theme;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Window;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;

/**
 * Fenêtre « Changer mon mot de passe », ouverte depuis l'en-tête par l'utilisateur connecté.
 * Trois champs : mot de passe actuel, nouveau mot de passe, confirmation.
 * Les erreurs s'affichent sous chaque champ (Formulaire, comme les autres écrans).
 */
public class ChangerMotDePasseDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    private final AuthController controller;
    private final Formulaire formulaire = new Formulaire();
    private final JLabel messageGlobal = Theme.erreur();
    private final JPasswordField ancien = Theme.champMotDePasse();
    private final JPasswordField nouveau = Theme.champMotDePasse();
    private final JPasswordField confirmation = Theme.champMotDePasse();

    public ChangerMotDePasseDialog(Window parent, AuthController controller) {
        super(parent, "Changer mon mot de passe", ModalityType.APPLICATION_MODAL);
        this.controller = controller;

        JPanel contenu = new JPanel(new BorderLayout(0, 14));
        contenu.setBackground(Theme.CARTE);
        contenu.setBorder(BorderFactory.createEmptyBorder(24, 28, 20, 28));

        JPanel titres = new JPanel();
        titres.setLayout(new BoxLayout(titres, BoxLayout.Y_AXIS));
        titres.setOpaque(false);
        titres.add(Theme.titre("Changer mon mot de passe"));
        titres.add(Theme.sousTitre("8 caractères minimum, avec des lettres et des chiffres."));
        contenu.add(titres, BorderLayout.NORTH);

        formulaire.ajouterLarge("ancien", "Mot de passe actuel", true, ancien);
        formulaire.ajouterLarge("nouveau", "Nouveau mot de passe", true, nouveau);
        formulaire.ajouterLarge("confirmation", "Confirmer le nouveau mot de passe", true, confirmation);
        contenu.add(formulaire, BorderLayout.CENTER);

        BoutonArrondi annuler = new BoutonArrondi("Annuler", BoutonArrondi.Style.SECONDAIRE);
        annuler.addActionListener(e -> dispose());
        BoutonArrondi enregistrer = new BoutonArrondi("Enregistrer", BoutonArrondi.Style.PRINCIPAL);
        enregistrer.addActionListener(e -> enregistrer());
        JPanel bas = new JPanel(new BorderLayout());
        bas.setOpaque(false);
        bas.add(messageGlobal, BorderLayout.WEST);
        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        boutons.setOpaque(false);
        boutons.add(annuler);
        boutons.add(enregistrer);
        bas.add(boutons, BorderLayout.EAST);
        contenu.add(bas, BorderLayout.SOUTH);

        setContentPane(contenu);
        getRootPane().setDefaultButton(enregistrer);
        setMinimumSize(new Dimension(460, 0));
        pack();
        setLocationRelativeTo(parent);
    }

    private void enregistrer() {
        Resultat<Void> resultat = controller.changerMotDePasse(ancien.getPassword(), nouveau.getPassword(),
                confirmation.getPassword());
        formulaire.afficherErreurs(resultat.erreurs());
        if (resultat.succes()) {
            Messages.information(this, resultat.message());
            dispose();
        } else {
            messageGlobal.setText(resultat.message());
            pack();
        }
    }
}
