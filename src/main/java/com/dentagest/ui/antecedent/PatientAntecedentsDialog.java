package com.dentagest.ui.antecedent;

import com.dentagest.dto.antecedent.AntecedentDto;
import com.dentagest.dto.patient.PatientDto;
import com.dentagest.ui.contrellers.AntecedentController;
import com.dentagest.ui.contrellers.Resultat;
import com.dentagest.ui.theme.BoutonArrondi;
import com.dentagest.ui.theme.Messages;
import com.dentagest.ui.theme.Theme;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Window;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;

/**
 * Antécédents d'un patient (BF-11) : le médecin ajoute ou retire des antécédents
 * choisis dans la liste de référence.
 */
public class PatientAntecedentsDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    private final AntecedentController controller;
    private final PatientDto patient;
    private final AntecedentTableModel modele = new AntecedentTableModel(false);
    private final JTable tableau = new JTable(modele);
    private final JComboBox<AntecedentDto> choix = new JComboBox<>();
    private final BoutonArrondi boutonRetirer = new BoutonArrondi("Retirer", BoutonArrondi.Style.DANGER);

    public PatientAntecedentsDialog(Window parent, AntecedentController controller, PatientDto patient) {
        super(parent, "Antécédents du patient", ModalityType.APPLICATION_MODAL);
        this.controller = controller;
        this.patient = patient;

        JPanel contenu = new JPanel(new BorderLayout(0, 14));
        contenu.setBackground(Theme.CARTE);
        contenu.setBorder(BorderFactory.createEmptyBorder(24, 28, 20, 28));

        JPanel titres = new JPanel();
        titres.setLayout(new BoxLayout(titres, BoxLayout.Y_AXIS));
        titres.setOpaque(false);
        titres.add(Theme.titre("Antécédents de " + patient.nomComplet()));
        titres.add(Theme.sousTitre("CIN " + patient.cin() + " — antécédents choisis dans la liste de référence"));
        contenu.add(titres, BorderLayout.NORTH);

        Theme.styliserTableau(tableau);
        tableau.getSelectionModel().addListSelectionListener(e -> boutonRetirer.setEnabled(selection() != null));
        contenu.add(Theme.defilement(tableau), BorderLayout.CENTER);

        // Ligne d'ajout : liste déroulante + bouton Ajouter ; bouton Retirer pour la ligne sélectionnée.
        Theme.styliserListe(choix);
        BoutonArrondi ajouter = new BoutonArrondi("Ajouter", BoutonArrondi.Style.PRINCIPAL);
        ajouter.addActionListener(e -> ajouter());
        boutonRetirer.addActionListener(e -> retirer());
        BoutonArrondi fermer = new BoutonArrondi("Fermer", BoutonArrondi.Style.SECONDAIRE);
        fermer.addActionListener(e -> dispose());

        JPanel ajout = new JPanel(new BorderLayout(10, 0));
        ajout.setOpaque(false);
        ajout.add(new JLabel("Ajouter un antécédent :"), BorderLayout.WEST);
        ajout.add(choix, BorderLayout.CENTER);
        ajout.add(ajouter, BorderLayout.EAST);
        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        boutons.setOpaque(false);
        boutons.add(boutonRetirer);
        boutons.add(fermer);
        JPanel bas = new JPanel(new BorderLayout(0, 12));
        bas.setOpaque(false);
        bas.add(ajout, BorderLayout.NORTH);
        bas.add(boutons, BorderLayout.SOUTH);
        contenu.add(bas, BorderLayout.SOUTH);

        setContentPane(contenu);
        charger();
        setSize(new Dimension(680, 480));
        setLocationRelativeTo(parent);
    }

    /** Recharge les antécédents du patient, puis propose seulement ceux qu'il n'a pas encore. */
    private void charger() {
        Resultat<List<AntecedentDto>> duPatient = controller.listerDuPatient(patient.idPatient());
        Resultat<List<AntecedentDto>> reference = controller.listerReference();
        if (!duPatient.succes() || !reference.succes()) {
            Messages.erreur(this, duPatient.succes() ? reference.message() : duPatient.message());
            return;
        }
        modele.remplir(duPatient.valeur());
        choix.removeAllItems();
        for (AntecedentDto a : reference.valeur()) {
            if (!dejaPresent(a, duPatient.valeur())) {
                choix.addItem(a);
            }
        }
        boutonRetirer.setEnabled(false);
    }

    private boolean dejaPresent(AntecedentDto antecedent, List<AntecedentDto> liste) {
        for (AntecedentDto a : liste) {
            if (a.idAntecedent().equals(antecedent.idAntecedent())) {
                return true;
            }
        }
        return false;
    }

    private AntecedentDto selection() {
        int ligne = tableau.getSelectedRow();
        return ligne < 0 ? null : modele.antecedentA(tableau.convertRowIndexToModel(ligne));
    }

    private void ajouter() {
        AntecedentDto choisi = (AntecedentDto) choix.getSelectedItem();
        if (choisi == null) {
            return;
        }
        Resultat<Void> resultat = controller.ajouterAuPatient(patient.idPatient(), choisi);
        if (!resultat.succes()) {
            Messages.erreur(this, resultat.message());
        }
        charger();
    }

    private void retirer() {
        AntecedentDto antecedent = selection();
        if (antecedent == null || !Messages.confirmer(this,
                "Retirer « " + antecedent.nom() + " » des antécédents de " + patient.nomComplet() + " ?")) {
            return;
        }
        Resultat<Void> resultat = controller.retirerDuPatient(patient.idPatient(), antecedent);
        if (!resultat.succes()) {
            Messages.erreur(this, resultat.message());
        }
        charger();
    }
}
