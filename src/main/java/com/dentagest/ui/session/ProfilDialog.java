package com.dentagest.ui.session;

import com.dentagest.dto.utilisateur.ProfilDto;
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
import javax.swing.JTextField;

/**
 * Fenêtre « Mon profil » (comme le profil du code du professeur) : l'utilisateur connecté voit son login
 * et son rôle, et modifie son nom, son prénom et son téléphone.
 */
public class ProfilDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    private final AuthController controller;
    private final Formulaire formulaire = new Formulaire();
    private final JLabel messageGlobal = Theme.erreur();
    private final JTextField nom = Theme.champ();
    private final JTextField prenom = Theme.champ();
    private final JTextField telephone = Theme.champ();
    private boolean modifie;

    public ProfilDialog(Window parent, AuthController controller) {
        super(parent, "Mon profil", ModalityType.APPLICATION_MODAL);
        this.controller = controller;

        JPanel contenu = new JPanel(new BorderLayout(0, 14));
        contenu.setBackground(Theme.CARTE);
        contenu.setBorder(BorderFactory.createEmptyBorder(24, 28, 20, 28));

        JPanel titres = new JPanel();
        titres.setLayout(new BoxLayout(titres, BoxLayout.Y_AXIS));
        titres.setOpaque(false);
        titres.add(Theme.titre("Mon profil"));
        JLabel compte = Theme.sousTitre(" ");
        titres.add(compte);
        contenu.add(titres, BorderLayout.NORTH);

        formulaire.ajouterLarge("nom", "Nom", true, nom);
        formulaire.ajouterLarge("prenom", "Prénom", true, prenom);
        formulaire.ajouterLarge("telephone", "Téléphone", false, telephone);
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

        Resultat<ProfilDto> profil = controller.monProfil();
        if (profil.succes()) {
            ProfilDto p = profil.valeur();
            compte.setText("Login : " + p.login() + " · Rôle : " + p.role());
            nom.setText(p.nom());
            prenom.setText(p.prenom());
            telephone.setText(p.telephone() == null ? "" : p.telephone());
        } else {
            messageGlobal.setText(profil.message());
        }

        setContentPane(contenu);
        getRootPane().setDefaultButton(enregistrer);
        setMinimumSize(new Dimension(460, 0));
        pack();
        setLocationRelativeTo(parent);
    }

    /** Vrai si le profil a été enregistré (l'en-tête doit alors relire le nom). */
    public boolean estModifie() {
        return modifie;
    }

    private void enregistrer() {
        Resultat<ProfilDto> resultat = controller.modifierMonProfil(nom.getText(), prenom.getText(),
                telephone.getText());
        formulaire.afficherErreurs(resultat.erreurs());
        if (resultat.succes()) {
            modifie = true;
            Messages.information(this, resultat.message());
            dispose();
        } else {
            messageGlobal.setText(resultat.message());
            pack();
        }
    }
}
