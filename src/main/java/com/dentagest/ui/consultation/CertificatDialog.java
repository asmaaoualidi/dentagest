package com.dentagest.ui.consultation;

import com.dentagest.dto.certificat.CertificatDto;
import com.dentagest.ui.contrellers.CertificatController;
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

/** « Établir certificat » : durée de repos (jamais négative) et texte du certificat (BF-22). */
public class CertificatDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    private final CertificatController controller;
    private final Long idConsultation;
    private final JPanel contenu = new JPanel(new BorderLayout(0, 16));
    private final Formulaire formulaire = new Formulaire();
    private final JTextField duree = Theme.champ();
    private final JTextField texte = Theme.champ();
    private CertificatDto resultatEnregistre;

    public CertificatDialog(Window parent, CertificatController controller, Long idConsultation) {
        super(parent, "Établir un certificat", ModalityType.APPLICATION_MODAL);
        this.controller = controller;
        this.idConsultation = idConsultation;

        contenu.setBackground(Theme.FOND);
        contenu.setBorder(BorderFactory.createEmptyBorder(22, 26, 22, 26));
        contenu.add(Theme.titre("Établir un certificat"), BorderLayout.NORTH);

        // Les clés « dureeRepos » et « contenu » sont celles de CertificatFormValidatorImpl.
        formulaire.ajouterLarge("dureeRepos", "Durée de repos en jours (0 si aucun)", true, duree);
        formulaire.ajouterLarge("contenu", "Contenu du certificat", true, texte);
        duree.setText("0");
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

        setContentPane(contenu);
        setResizable(false);
        pack();
        setSize(Math.max(getWidth(), 520), getHeight());
        setLocationRelativeTo(parent);
    }

    /** Le certificat enregistré, ou null si la fenêtre a été fermée sans enregistrer. */
    public CertificatDto getResultat() {
        return resultatEnregistre;
    }

    private void enregistrer() {
        Resultat<CertificatDto> resultat = controller.creer(idConsultation, duree.getText(), texte.getText());
        formulaire.afficherErreurs(resultat.erreurs());
        if (resultat.succes()) {
            resultatEnregistre = resultat.valeur();
            dispose();
        } else if (resultat.erreurs().isEmpty()) {
            Messages.erreur(contenu, resultat.message());
        }
    }
}
