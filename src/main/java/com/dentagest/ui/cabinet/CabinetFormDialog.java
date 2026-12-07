package com.dentagest.ui.cabinet;

import com.dentagest.dto.cabinet.CabinetDto;
import com.dentagest.dto.cabinet.CabinetRequest;
import com.dentagest.ui.contrellers.CabinetController;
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

/** Formulaire de création ou de modification d'un cabinet (BF-05). */
public class CabinetFormDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    private final CabinetController controller;
    private final CabinetDto cabinet; // null = création
    private final Formulaire formulaire = new Formulaire();
    private final JLabel messageGlobal = Theme.erreur();

    private final JTextField nom = Theme.champ();
    private final JTextField adresse = Theme.champ();
    private final JTextField telephone = Theme.champ();
    private final JTextField email = Theme.champ();
    private final JTextField ice = Theme.champ();

    private boolean enregistre;

    public CabinetFormDialog(Window parent, CabinetController controller, CabinetDto cabinet) {
        super(parent, cabinet == null ? "Nouveau cabinet" : "Modifier le cabinet", ModalityType.APPLICATION_MODAL);
        this.controller = controller;
        this.cabinet = cabinet;

        JPanel contenu = new JPanel(new BorderLayout(0, 14));
        contenu.setBackground(Theme.CARTE);
        contenu.setBorder(BorderFactory.createEmptyBorder(24, 28, 20, 28));

        JPanel titres = new JPanel();
        titres.setLayout(new BoxLayout(titres, BoxLayout.Y_AXIS));
        titres.setOpaque(false);
        titres.add(Theme.titre(cabinet == null ? "Nouveau cabinet" : "Modifier « " + cabinet.nom() + " »"));
        titres.add(Theme.sousTitre("Ces informations sont imprimées en en-tête des factures, ordonnances et certificats."));
        contenu.add(titres, BorderLayout.NORTH);

        formulaire.ajouterLarge("nom", "Nom du cabinet", true, nom);
        formulaire.ajouterLarge("adresse", "Adresse", true, adresse);
        formulaire.ajouter("telephone", "Téléphone", true, telephone);
        formulaire.ajouter("email", "Email", false, email);
        formulaire.ajouterLarge("ice", "ICE (Identifiant Commun de l'Entreprise, 15 chiffres)", true, ice);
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
        remplir();
        setMinimumSize(new Dimension(620, 0));
        pack();
        setLocationRelativeTo(parent);
    }

    /** Vrai si l'utilisateur a enregistré (la liste doit alors être rechargée). */
    public boolean estEnregistre() {
        return enregistre;
    }

    private void remplir() {
        if (cabinet == null) {
            return;
        }
        nom.setText(cabinet.nom());
        adresse.setText(cabinet.adresse());
        telephone.setText(cabinet.telephone());
        email.setText(cabinet.email() == null ? "" : cabinet.email());
        ice.setText(cabinet.ice());
    }

    private void enregistrer() {
        CabinetRequest request = new CabinetRequest(nom.getText(), adresse.getText(), telephone.getText(),
                email.getText(), ice.getText());
        Resultat<CabinetDto> resultat = cabinet == null
                ? controller.creer(request)
                : controller.modifier(cabinet.idCabinet(), request);

        formulaire.afficherErreurs(resultat.erreurs());
        if (resultat.succes()) {
            enregistre = true;
            Messages.information(this, resultat.message());
            dispose();
        } else {
            messageGlobal.setText(resultat.message());
            pack();
        }
    }
}
