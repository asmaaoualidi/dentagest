package com.dentagest.ui.acte;

import com.dentagest.dto.catalogue.ActDto;
import com.dentagest.ui.contrellers.ActController;
import com.dentagest.ui.contrellers.Resultat;
import com.dentagest.ui.theme.BoutonArrondi;
import com.dentagest.ui.theme.Formulaire;
import com.dentagest.ui.theme.Messages;
import com.dentagest.ui.theme.Theme;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Window;
import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JTextField;

/** Fenêtre de saisie d'un acte du catalogue : création ou modification (BF-18). */
public class ActeFormDialog extends JDialog {

    public enum Mode { CREATION, MODIFICATION }

    private static final long serialVersionUID = 1L;

    private final ActController controller;
    private final ActDto acte;
    private final Mode mode;
    private final JPanel contenu = new JPanel(new BorderLayout(0, 16));
    private final Formulaire formulaire = new Formulaire();
    private final JTextField nom = Theme.champ();
    private final JTextField prixBase = Theme.champ();
    private boolean enregistre;

    public ActeFormDialog(Window parent, ActController controller, ActDto acte, Mode mode) {
        super(parent, mode == Mode.CREATION ? "Nouvel acte" : "Modifier l'acte", ModalityType.APPLICATION_MODAL);
        this.controller = controller;
        this.acte = acte;
        this.mode = mode;

        contenu.setBackground(Theme.FOND);
        contenu.setBorder(BorderFactory.createEmptyBorder(22, 26, 22, 26));
        contenu.add(Theme.titre(mode == Mode.CREATION ? "Nouvel acte" : "Modifier l'acte"), BorderLayout.NORTH);

        // Les clés « nom » et « prixBase » sont celles renvoyées par ActFormValidatorImpl.
        formulaire.ajouterLarge("nom", "Nom de l'acte", true, nom);
        formulaire.ajouterLarge("prixBase", "Prix de base (MAD, strictement positif)", true, prixBase);
        contenu.add(formulaire, BorderLayout.CENTER);

        BoutonArrondi annuler = new BoutonArrondi("Annuler", BoutonArrondi.Style.SECONDAIRE);
        annuler.addActionListener(e -> dispose());
        BoutonArrondi valider = new BoutonArrondi("Enregistrer", BoutonArrondi.Style.PRINCIPAL);
        valider.addActionListener(e -> enregistrer());
        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        boutons.setOpaque(false);
        boutons.add(annuler);
        boutons.add(valider);
        contenu.add(boutons, BorderLayout.SOUTH);

        if (mode == Mode.MODIFICATION && acte != null) {
            nom.setText(acte.nom());
            prixBase.setText(acte.prixBase().toPlainString());
        }

        setContentPane(contenu);
        getRootPane().setDefaultButton(null);
        setResizable(false);
        pack();
        setLocationRelativeTo(parent);
    }

    public boolean estEnregistre() {
        return enregistre;
    }

    private void enregistrer() {
        Resultat<ActDto> resultat = mode == Mode.CREATION
                ? controller.creer(nom.getText(), prixBase.getText())
                : controller.modifier(acte.idAct(), nom.getText(), prixBase.getText());
        formulaire.afficherErreurs(resultat.erreurs());
        if (resultat.succes()) {
            enregistre = true;
            Messages.information(contenu, resultat.message());
            dispose();
        } else if (resultat.erreurs().isEmpty()) {
            Messages.erreur(contenu, resultat.message());
        }
    }
}