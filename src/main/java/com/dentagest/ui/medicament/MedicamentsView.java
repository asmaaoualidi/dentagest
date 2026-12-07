package com.dentagest.ui.medicament;

import com.dentagest.dto.catalogue.MedicamentDto;
import com.dentagest.securite.ControleAcces;
import com.dentagest.securite.Droit;
import com.dentagest.ui.contrellers.MedicamentController;
import com.dentagest.ui.contrellers.Resultat;
import com.dentagest.ui.theme.BoutonArrondi;
import com.dentagest.ui.theme.Messages;
import com.dentagest.ui.theme.Theme;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingUtilities;

/**
 * Écran « Médicaments » : catalogue des médicaments (BF-21).
 * Administrateur : Nouveau, Modifier, Supprimer. Médecin : consultation seule.
 */
public class MedicamentsView extends JPanel {

    private static final long serialVersionUID = 1L;

    private final MedicamentController controller;
    private final boolean peutGerer;
    private final MedicamentTableModel modele = new MedicamentTableModel();
    private final JTable tableau = new JTable(modele);
    private final JLabel compteur = Theme.sousTitre(" ");
    private final BoutonArrondi boutonModifier = new BoutonArrondi("Modifier", BoutonArrondi.Style.SECONDAIRE);
    private final BoutonArrondi boutonSupprimer = new BoutonArrondi("Supprimer", BoutonArrondi.Style.SECONDAIRE);

    public MedicamentsView(MedicamentController controller, ControleAcces controleAcces) {
        super(new BorderLayout(0, 18));
        this.controller = controller;
        this.peutGerer = controleAcces.peutGerer(Droit.CATALOGUE_MEDICAMENTS);
        setBackground(Theme.FOND);
        setBorder(BorderFactory.createEmptyBorder(26, 30, 26, 30));

        add(creerEnTete(), BorderLayout.NORTH);
        add(creerTableau(), BorderLayout.CENTER);
        actualiserBoutons();
        charger();
    }

    private JPanel creerEnTete() {
        JPanel entete = new JPanel(new BorderLayout());
        entete.setOpaque(false);
        JPanel titres = new JPanel();
        titres.setLayout(new BoxLayout(titres, BoxLayout.Y_AXIS));
        titres.setOpaque(false);
        titres.add(Theme.titre("Médicaments"));
        titres.add(Theme.sousTitre(peutGerer
                ? "Catalogue des médicaments prescriptibles"
                : "Catalogue des médicaments (lecture seule pour votre rôle)"));
        entete.add(titres, BorderLayout.WEST);

        if (peutGerer) {
            BoutonArrondi nouveau = new BoutonArrondi("+ Nouveau médicament", BoutonArrondi.Style.PRINCIPAL);
            nouveau.addActionListener(e -> ouvrir(null, MedicamentFormDialog.Mode.CREATION));
            JPanel droite = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 6));
            droite.setOpaque(false);
            droite.add(nouveau);
            entete.add(droite, BorderLayout.EAST);
        }

        JPanel tout = new JPanel(new BorderLayout());
        tout.setOpaque(false);
        tout.add(entete, BorderLayout.NORTH);

        if (peutGerer) {
            JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
            actions.setOpaque(false);
            actions.setBorder(BorderFactory.createEmptyBorder(16, 0, 0, 0));
            boutonModifier.addActionListener(e -> ouvrir(medicamentSelectionne(), MedicamentFormDialog.Mode.MODIFICATION));
            boutonSupprimer.addActionListener(e -> supprimer());
            actions.add(boutonModifier);
            actions.add(boutonSupprimer);
            tout.add(actions, BorderLayout.SOUTH);
        }
        return tout;
    }

    private JPanel creerTableau() {
        Theme.styliserTableau(tableau);
        tableau.getSelectionModel().addListSelectionListener(e -> actualiserBoutons());
        tableau.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (peutGerer && e.getClickCount() == 2 && medicamentSelectionne() != null) {
                    ouvrir(medicamentSelectionne(), MedicamentFormDialog.Mode.MODIFICATION);
                }
            }
        });
        JPanel carte = Theme.carte();
        carte.setLayout(new BorderLayout(0, 10));
        carte.add(Theme.defilement(tableau), BorderLayout.CENTER);
        carte.add(compteur, BorderLayout.SOUTH);
        return carte;
    }

    private void charger() {
        Resultat<List<MedicamentDto>> resultat = controller.lister();
        if (resultat.succes()) {
            modele.remplir(resultat.valeur());
            compteur.setText(resultat.valeur().size() + " médicament(s)");
        } else {
            Messages.erreur(this, resultat.message());
        }
        actualiserBoutons();
    }

    private MedicamentDto medicamentSelectionne() {
        int ligne = tableau.getSelectedRow();
        return ligne < 0 ? null : modele.medicamentA(tableau.convertRowIndexToModel(ligne));
    }

    private void actualiserBoutons() {
        boolean selection = medicamentSelectionne() != null;
        boutonModifier.setEnabled(selection);
        boutonSupprimer.setEnabled(selection);
    }

    private void ouvrir(MedicamentDto medicament, MedicamentFormDialog.Mode mode) {
        if (mode != MedicamentFormDialog.Mode.CREATION && medicament == null) {
            return;
        }
        MedicamentFormDialog dialogue = new MedicamentFormDialog(SwingUtilities.getWindowAncestor(this), controller, medicament, mode);
        dialogue.setVisible(true);
        if (dialogue.estEnregistre()) {
            charger();
        }
    }

    private void supprimer() {
        MedicamentDto medicament = medicamentSelectionne();
        if (medicament == null) {
            return;
        }
        int choix = JOptionPane.showConfirmDialog(this,
                "Supprimer le médicament « " + medicament.nom() + " » ?", "Confirmation",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (choix != JOptionPane.YES_OPTION) {
            return;
        }
        Resultat<Void> resultat = controller.supprimer(medicament.idMedicament());
        if (resultat.succes()) {
            charger();
        } else {
            // RG-12 : « Ce médicament figure dans des prescriptions : suppression impossible. »
            Messages.erreur(this, resultat.message());
        }
    }
}