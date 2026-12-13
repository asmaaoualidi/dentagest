package com.dentagest.ui.consultation;

import com.dentagest.dto.catalogue.ActDto;
import com.dentagest.dto.consultation.ConsultationDto;
import com.dentagest.ui.contrellers.ActController;
import com.dentagest.ui.contrellers.ConsultationController;
import com.dentagest.ui.contrellers.Resultat;
import com.dentagest.ui.theme.BoutonArrondi;
import com.dentagest.ui.theme.Formulaire;
import com.dentagest.ui.theme.Messages;
import com.dentagest.ui.theme.Theme;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Window;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JTextField;

/** Ajout d'un acte à une consultation : acte du catalogue, dent facultative, prix appliqué (BF-16). */
public class ActeRealiseDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    private final ConsultationController controller;
    private final Long idConsultation;
    private final JPanel contenu = new JPanel(new BorderLayout(0, 16));
    private final Formulaire formulaire = new Formulaire();
    private final JComboBox<ActDto> acte = new JComboBox<>();
    private final JTextField dent = Theme.champ();
    private final JTextField prix = Theme.champ();
    private ConsultationDto resultatEnregistre;

    public ActeRealiseDialog(Window parent, ConsultationController controller, ActController actController,
                             Long idConsultation) {
        super(parent, "Ajouter un acte", ModalityType.APPLICATION_MODAL);
        this.controller = controller;
        this.idConsultation = idConsultation;

        Theme.styliserListe(acte);
        Rendus.texte(acte, a -> a.nom() + " (" + a.prixBase().toPlainString() + " MAD)");
        Resultat<List<ActDto>> actes = actController.lister();
        if (actes.succes()) {
            actes.valeur().forEach(acte::addItem);
        } else {
            Messages.erreur(parent, actes.message());
        }

        contenu.setBackground(Theme.FOND);
        contenu.setBorder(BorderFactory.createEmptyBorder(22, 26, 22, 26));
        contenu.add(Theme.titre("Ajouter un acte"), BorderLayout.NORTH);

        // Les clés sont celles de ConsultationFormValidatorImpl (idAct, numeroDent, prixApplique).
        formulaire.ajouterLarge("idAct", "Acte du catalogue", true, acte);
        formulaire.ajouter("numeroDent", "Dent (facultatif, ex. 38)", false, dent);
        formulaire.ajouter("prixApplique", "Prix appliqué (vide = prix de base)", false, prix);
        contenu.add(formulaire, BorderLayout.CENTER);

        BoutonArrondi annuler = new BoutonArrondi("Annuler", BoutonArrondi.Style.SECONDAIRE);
        annuler.addActionListener(e -> dispose());
        BoutonArrondi valider = new BoutonArrondi("Ajouter", BoutonArrondi.Style.PRINCIPAL);
        valider.addActionListener(e -> enregistrer());
        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        boutons.setOpaque(false);
        boutons.add(annuler);
        boutons.add(valider);
        contenu.add(boutons, BorderLayout.SOUTH);

        setContentPane(contenu);
        setResizable(false);
        pack();
        setLocationRelativeTo(parent);
    }

    /** La consultation mise à jour (total recalculé), ou null si rien n'a été ajouté. */
    public ConsultationDto getResultat() {
        return resultatEnregistre;
    }

    private void enregistrer() {
        ActDto choisi = (ActDto) acte.getSelectedItem();
        Resultat<ConsultationDto> resultat = controller.ajouterActe(idConsultation,
                choisi == null ? null : choisi.idAct(), dent.getText(), prix.getText());
        formulaire.afficherErreurs(resultat.erreurs());
        if (resultat.succes()) {
            resultatEnregistre = resultat.valeur();
            dispose();
        } else if (resultat.erreurs().isEmpty()) {
            Messages.erreur(contenu, resultat.message());
        }
    }
}
