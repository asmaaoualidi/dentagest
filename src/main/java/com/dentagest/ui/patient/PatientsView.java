package com.dentagest.ui.patient;

import com.dentagest.dto.patient.PatientDto;
import com.dentagest.securite.ControleAcces;
import com.dentagest.securite.Droit;
import com.dentagest.ui.antecedent.PatientAntecedentsDialog;
import com.dentagest.ui.contrellers.AntecedentController;
import com.dentagest.ui.contrellers.PatientController;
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
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/**
 * Écran E-02 Patients : liste, recherche par CIN, nom ou prénom, Nouveau, Voir, Modifier.
 * Secrétaire : tous les boutons. Médecin : consultation seule (« Nouveau » et « Modifier » masqués).
 * Médecin : bouton « Antécédents » pour gérer les antécédents du patient sélectionné (BF-11).
 */
public class PatientsView extends JPanel {

    private static final long serialVersionUID = 1L;

    private final PatientController controller;
    private final AntecedentController antecedentController;
    private final boolean peutGerer;
    private final boolean voitAntecedents;
    private final PatientTableModel modele = new PatientTableModel();
    private final JTable tableau = new JTable(modele);
    private final JTextField recherche = Theme.champ();
    private final JLabel compteur = Theme.sousTitre(" ");
    private final BoutonArrondi boutonVoir = new BoutonArrondi("Voir", BoutonArrondi.Style.SECONDAIRE);
    private final BoutonArrondi boutonModifier = new BoutonArrondi("Modifier", BoutonArrondi.Style.SECONDAIRE);
    private final BoutonArrondi boutonAntecedents = new BoutonArrondi("Antécédents", BoutonArrondi.Style.SECONDAIRE);

    public PatientsView(PatientController controller, AntecedentController antecedentController,
                        ControleAcces controleAcces) {
        super(new BorderLayout(0, 18));
        this.controller = controller;
        this.antecedentController = antecedentController;
        this.peutGerer = controleAcces.peutGerer(Droit.PATIENTS);
        // La secrétaire ne voit pas les antécédents : ce sont des données médicales (BNF-02).
        this.voitAntecedents = controleAcces.peutConsulter(Droit.ANTECEDENTS);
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
        titres.add(Theme.titre("Patients"));
        titres.add(Theme.sousTitre(peutGerer
                ? "Création, modification, recherche et consultation des fiches patients"
                : "Consultation des fiches patients (lecture seule pour votre rôle)"));
        entete.add(titres, BorderLayout.WEST);

        if (peutGerer) {
            BoutonArrondi nouveau = new BoutonArrondi("+ Nouveau patient", BoutonArrondi.Style.PRINCIPAL);
            nouveau.addActionListener(e -> ouvrir(null, PatientFormDialog.Mode.CREATION));
            JPanel droite = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 6));
            droite.setOpaque(false);
            droite.add(nouveau);
            entete.add(droite, BorderLayout.EAST);
        }

        JPanel barre = new JPanel(new BorderLayout(10, 0));
        barre.setOpaque(false);
        barre.setBorder(BorderFactory.createEmptyBorder(16, 0, 0, 0));
        recherche.setToolTipText("Rechercher par CIN, nom ou prénom");
        recherche.addActionListener(e -> charger());
        BoutonArrondi chercher = new BoutonArrondi("Rechercher", BoutonArrondi.Style.SECONDAIRE);
        chercher.addActionListener(e -> charger());
        JPanel gauche = new JPanel(new BorderLayout(10, 0));
        gauche.setOpaque(false);
        gauche.add(new JLabel("CIN, nom ou prénom :"), BorderLayout.WEST);
        gauche.add(recherche, BorderLayout.CENTER);
        gauche.add(chercher, BorderLayout.EAST);
        barre.add(gauche, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        boutonVoir.addActionListener(e -> ouvrir(patientSelectionne(), PatientFormDialog.Mode.CONSULTATION));
        actions.add(boutonVoir);
        if (voitAntecedents) {
            boutonAntecedents.addActionListener(e -> ouvrirAntecedents());
            actions.add(boutonAntecedents);
        }
        if (peutGerer) {
            boutonModifier.addActionListener(e -> ouvrir(patientSelectionne(), PatientFormDialog.Mode.MODIFICATION));
            actions.add(boutonModifier);
        }
        barre.add(actions, BorderLayout.EAST);

        JPanel tout = new JPanel(new BorderLayout());
        tout.setOpaque(false);
        tout.add(entete, BorderLayout.NORTH);
        tout.add(barre, BorderLayout.SOUTH);
        return tout;
    }

    private JPanel creerTableau() {
        Theme.styliserTableau(tableau);
        tableau.getSelectionModel().addListSelectionListener(e -> actualiserBoutons());
        tableau.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && patientSelectionne() != null) {
                    ouvrir(patientSelectionne(), PatientFormDialog.Mode.CONSULTATION);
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
        Resultat<List<PatientDto>> resultat = controller.rechercher(recherche.getText());
        if (resultat.succes()) {
            modele.remplir(resultat.valeur());
            compteur.setText(resultat.valeur().size() + " patient(s)");
        } else {
            Messages.erreur(this, resultat.message());
        }
        actualiserBoutons();
    }

    private PatientDto patientSelectionne() {
        int ligne = tableau.getSelectedRow();
        return ligne < 0 ? null : modele.patientA(tableau.convertRowIndexToModel(ligne));
    }

    private void actualiserBoutons() {
        boolean selection = patientSelectionne() != null;
        boutonVoir.setEnabled(selection);
        boutonModifier.setEnabled(selection);
        boutonAntecedents.setEnabled(selection);
    }

    private void ouvrirAntecedents() {
        PatientDto patient = patientSelectionne();
        if (patient != null) {
            new PatientAntecedentsDialog(SwingUtilities.getWindowAncestor(this), antecedentController, patient)
                    .setVisible(true);
        }
    }

    private void ouvrir(PatientDto patient, PatientFormDialog.Mode mode) {
        if (mode != PatientFormDialog.Mode.CREATION && patient == null) {
            return;
        }
        PatientFormDialog dialogue = new PatientFormDialog(SwingUtilities.getWindowAncestor(this),
                controller, patient, mode);
        dialogue.setVisible(true);
        if (dialogue.estEnregistre()) {
            charger();
        }
    }
}
