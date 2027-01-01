package com.dentagest.ui.consultation;

import com.dentagest.dto.catalogue.MedicamentDto;
import com.dentagest.dto.ordonnance.OrdonnanceDto;
import com.dentagest.dto.ordonnance.PrescriptionRequest;
import com.dentagest.ui.controller.MedicamentController;
import com.dentagest.ui.controller.OrdonnanceController;
import com.dentagest.ui.controller.Resultat;
import com.dentagest.ui.theme.BoutonArrondi;
import com.dentagest.ui.theme.Messages;
import com.dentagest.ui.theme.Theme;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Window;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;

/**
 * « Établir ordonnance » : on ajoute des lignes (médicament, quantité, posologie) puis on enregistre
 * l'ordonnance en une fois. Au moins une ligne est exigée par le service (BF-19), quantité > 0 (BF-20).
 */
public class OrdonnanceDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    private final OrdonnanceController controller;
    private final Long idConsultation;
    private final JPanel contenu = new JPanel(new BorderLayout(0, 14));
    private final JComboBox<MedicamentDto> medicament = new JComboBox<>();
    private final JSpinner quantite = new JSpinner(new SpinnerNumberModel(1, 1, 999, 1));
    private final JTextField posologie = Theme.champ();
    private final DefaultTableModel modeleLignes = new DefaultTableModel(
            new String[]{"Médicament", "Quantité", "Posologie"}, 0) {
        private static final long serialVersionUID = 1L;

        @Override
        public boolean isCellEditable(int ligne, int colonne) {
            return false;
        }
    };
    private final JTable tableau = new JTable(modeleLignes);
    private final List<PrescriptionRequest> lignes = new ArrayList<>();
    private OrdonnanceDto resultatEnregistre;

    public OrdonnanceDialog(Window parent, OrdonnanceController controller, MedicamentController medicamentController,
                            Long idConsultation) {
        super(parent, "Établir une ordonnance", ModalityType.APPLICATION_MODAL);
        this.controller = controller;
        this.idConsultation = idConsultation;

        Theme.styliserListe(medicament);
        Rendus.texte(medicament, MedicamentDto::libelle);
        Resultat<List<MedicamentDto>> catalogue = medicamentController.lister();
        if (catalogue.succes()) {
            catalogue.valeur().forEach(medicament::addItem);
        } else {
            Messages.erreur(parent, catalogue.message());
        }
        Theme.styliserChamp(posologie);

        contenu.setBackground(Theme.FOND);
        contenu.setBorder(BorderFactory.createEmptyBorder(22, 26, 22, 26));
        contenu.add(Theme.titre("Établir une ordonnance"), BorderLayout.NORTH);

        // Ligne de saisie, sur deux rangées
        JPanel rangee1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        rangee1.setOpaque(false);
        rangee1.add(medicament);
        rangee1.add(new JLabel("Qté"));
        rangee1.add(quantite);

        BoutonArrondi ajouter = new BoutonArrondi("Ajouter la ligne", BoutonArrondi.Style.SECONDAIRE);
        ajouter.addActionListener(e -> ajouterLigne());

        JPanel rangee2 = new JPanel(new BorderLayout(10, 0));
        rangee2.setOpaque(false);
        rangee2.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
        rangee2.add(new JLabel("Posologie"), BorderLayout.WEST);
        rangee2.add(posologie, BorderLayout.CENTER);
        rangee2.add(ajouter, BorderLayout.EAST);

        JPanel saisie = new JPanel(new BorderLayout(0, 8));
        saisie.setOpaque(false);
        saisie.add(rangee1, BorderLayout.NORTH);
        saisie.add(rangee2, BorderLayout.SOUTH);

        Theme.styliserTableau(tableau);
        JPanel carte = Theme.carte();
        carte.setLayout(new BorderLayout(0, 10));
        carte.add(saisie, BorderLayout.NORTH);
        carte.add(Theme.defilement(tableau), BorderLayout.CENTER);
        BoutonArrondi retirer = new BoutonArrondi("Retirer la ligne", BoutonArrondi.Style.SECONDAIRE);
        retirer.addActionListener(e -> retirerLigne());
        JPanel basCarte = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        basCarte.setOpaque(false);
        basCarte.add(retirer);
        carte.add(basCarte, BorderLayout.SOUTH);
        contenu.add(carte, BorderLayout.CENTER);

        BoutonArrondi annuler = new BoutonArrondi("Annuler", BoutonArrondi.Style.SECONDAIRE);
        annuler.addActionListener(e -> dispose());
        BoutonArrondi valider = new BoutonArrondi("Enregistrer l'ordonnance", BoutonArrondi.Style.PRINCIPAL);
        valider.addActionListener(e -> enregistrer());
        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        boutons.setOpaque(false);
        boutons.add(annuler);
        boutons.add(valider);
        contenu.add(boutons, BorderLayout.SOUTH);

        setContentPane(contenu);
        setSize(900, 560);
        setLocationRelativeTo(parent);
    }

    /** L'ordonnance enregistrée, ou null si la fenêtre a été fermée sans enregistrer. */
    public OrdonnanceDto getResultat() {
        return resultatEnregistre;
    }

    private void ajouterLigne() {
        MedicamentDto choisi = (MedicamentDto) medicament.getSelectedItem();
        if (choisi == null) {
            Messages.erreur(contenu, "Le catalogue des médicaments est vide.");
            return;
        }
        int qte = (Integer) quantite.getValue();
        String poso = posologie.getText().trim();
        lignes.add(new PrescriptionRequest(choisi.idMedicament(), qte, poso));
        modeleLignes.addRow(new Object[]{choisi.libelle(), qte, poso});
        posologie.setText("");
        quantite.setValue(1);
    }

    private void retirerLigne() {
        int ligne = tableau.getSelectedRow();
        if (ligne >= 0) {
            lignes.remove(ligne);
            modeleLignes.removeRow(ligne);
        }
    }

    private void enregistrer() {
        Resultat<OrdonnanceDto> resultat = controller.creer(idConsultation, new ArrayList<>(lignes));
        if (resultat.succes()) {
            resultatEnregistre = resultat.valeur();
            dispose();
        } else {
            // Exemple : « Ajoutez au moins un médicament à l'ordonnance. »
            Messages.erreur(contenu, resultat.message());
        }
    }
}
