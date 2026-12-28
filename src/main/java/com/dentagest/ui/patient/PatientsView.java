package com.dentagest.ui.patient;

import com.dentagest.config.ApplicationContext;
import com.dentagest.dto.antecedent.AntecedentDto;
import com.dentagest.dto.dossier.DossierMedicalDto;
import com.dentagest.dto.patient.PatientDto;
import com.dentagest.dto.patient.PatientPageDto;
import com.dentagest.securite.ControleAcces;
import com.dentagest.securite.Droit;
import com.dentagest.ui.controller.AntecedentController;
import com.dentagest.ui.controller.DossierMedicalController;
import com.dentagest.ui.controller.PatientController;
import com.dentagest.ui.controller.Resultat;
import com.dentagest.ui.dossier.DossierMedicalDialog;
import com.dentagest.ui.theme.BoutonArrondi;
import com.dentagest.ui.theme.Messages;
import com.dentagest.ui.theme.Theme;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.concurrent.ExecutionException;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;

/**
 * Écran « Patients et dossiers médicaux » (une seule entrée du menu, comme demandé par le professeur).
 *   - liste paginée des patients, recherche par CIN, nom ou prénom ;
 *   - sélectionner un patient affiche l'aperçu de son dossier ; double-clic ou « Dossier médical »
 *     ouvre la fenêtre complète du dossier (DossierMedicalDialog) ;
 *   - secrétaire et médecin ont les mêmes droits sur les patients (créer, modifier, rechercher).
 *
 * Threads : la recherche et l'aperçu du dossier sont lus dans des SwingWorker (arrière-plan).
 * Si l'utilisateur change de patient ou désélectionne (clic dans une zone vide ou touche Échap)
 * pendant un chargement, ce chargement est annulé et son résultat est ignoré.
 *
 * « Rafraîchir » (ou F5) relit la page affichée : un patient ajouté depuis un autre poste apparaît.
 * Échap désélectionne le patient et vide la recherche : la liste entière revient.
 */
public class PatientsView extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final int TAILLE_PAGE = 10;

    private final ApplicationContext contexte;
    private final PatientController controller;
    private final DossierMedicalController dossierController;
    private final AntecedentController antecedentController;
    private final boolean peutGerer;
    private final boolean voitAntecedents;

    private final PatientTableModel modele = new PatientTableModel();
    private final JTable tableau = new JTable(modele);
    private final JTextField recherche = Theme.champ();
    private final JLabel compteur = Theme.sousTitre(" ");
    private final BoutonArrondi boutonVoir = new BoutonArrondi("Voir la fiche", BoutonArrondi.Style.SECONDAIRE);
    private final BoutonArrondi boutonModifier = new BoutonArrondi("Modifier", BoutonArrondi.Style.SECONDAIRE);
    private final BoutonArrondi boutonDossier = new BoutonArrondi("Dossier médical", BoutonArrondi.Style.PRINCIPAL);
    private final BoutonArrondi precedent = new BoutonArrondi("< Précédent", BoutonArrondi.Style.SECONDAIRE);
    private final BoutonArrondi suivant = new BoutonArrondi("Suivant >", BoutonArrondi.Style.SECONDAIRE);
    private final JLabel titreApercu = new JLabel("Aucun patient sélectionné");
    private final JTextArea texteApercu = new JTextArea();

    private int page = 1;
    private int nombrePages = 1;

    /** Chargements en cours (null s'il n'y en a pas). */
    private SwingWorker<Resultat<PatientPageDto>, Void> rechercheEnCours;
    private SwingWorker<String, Void> apercuEnCours;
    /**
     * Numéro du dernier aperçu demandé. Un thread qui termine en retard (son numéro n'est plus le dernier)
     * ne touche pas à l'écran : on n'affiche jamais le dossier d'un patient qui n'est plus sélectionné.
     */
    private int numeroApercu;
    /** Patient à resélectionner après « Rafraîchir » (null si aucun). */
    private Long idAReselectionner;

    public PatientsView(ApplicationContext contexte) {
        super(new BorderLayout(0, 18));
        this.contexte = contexte;
        this.controller = contexte.getPatientController();
        this.dossierController = contexte.getDossierMedicalController();
        this.antecedentController = contexte.getAntecedentController();
        ControleAcces acces = contexte.getControleAcces();
        this.peutGerer = acces.peutGerer(Droit.PATIENTS);
        // La secrétaire ne voit pas les antécédents : ce sont des données médicales (BNF-02).
        this.voitAntecedents = acces.peutConsulter(Droit.ANTECEDENTS);
        setBackground(Theme.FOND);
        setBorder(BorderFactory.createEmptyBorder(26, 30, 26, 30));

        add(creerEnTete(), BorderLayout.NORTH);
        add(creerTableau(), BorderLayout.CENTER);
        add(creerApercu(), BorderLayout.EAST);
        installerRaccourcis();
        actualiserBoutons();
        afficherAucuneSelection();
        rechercher(1);
    }

    // ------------------------------------------------------------------ construction

    private JPanel creerEnTete() {
        JPanel entete = new JPanel(new BorderLayout());
        entete.setOpaque(false);
        JPanel titres = new JPanel();
        titres.setLayout(new BoxLayout(titres, BoxLayout.Y_AXIS));
        titres.setOpaque(false);
        titres.add(Theme.titre("Patients et dossiers médicaux"));
        titres.add(Theme.sousTitre("Sélectionnez ou recherchez un patient pour ouvrir son dossier médical"));
        entete.add(titres, BorderLayout.WEST);

        if (peutGerer) {
            BoutonArrondi nouveau = new BoutonArrondi("+ Nouveau patient", BoutonArrondi.Style.PRINCIPAL);
            nouveau.addActionListener(e -> ouvrirFiche(null, PatientFormDialog.Mode.CREATION));
            JPanel droite = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 6));
            droite.setOpaque(false);
            droite.add(nouveau);
            entete.add(droite, BorderLayout.EAST);
        }

        JPanel barre = new JPanel(new BorderLayout(10, 0));
        barre.setOpaque(false);
        barre.setBorder(BorderFactory.createEmptyBorder(16, 0, 0, 0));
        recherche.setToolTipText("Rechercher par CIN, nom ou prénom");
        recherche.addActionListener(e -> rechercher(1));
        BoutonArrondi chercher = new BoutonArrondi("Rechercher", BoutonArrondi.Style.SECONDAIRE);
        chercher.addActionListener(e -> rechercher(1));
        BoutonArrondi rafraichir = new BoutonArrondi("Rafraîchir", BoutonArrondi.Style.SECONDAIRE);
        rafraichir.setToolTipText("Relire la liste depuis la base (touche F5)");
        rafraichir.addActionListener(e -> rafraichir());
        JPanel boutonsRecherche = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        boutonsRecherche.setOpaque(false);
        boutonsRecherche.add(chercher);
        boutonsRecherche.add(rafraichir);
        JPanel gauche = new JPanel(new BorderLayout(10, 0));
        gauche.setOpaque(false);
        gauche.add(new JLabel("CIN, nom ou prénom :"), BorderLayout.WEST);
        gauche.add(recherche, BorderLayout.CENTER);
        gauche.add(boutonsRecherche, BorderLayout.EAST);
        barre.add(gauche, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        boutonVoir.addActionListener(e -> ouvrirFiche(patientSelectionne(), PatientFormDialog.Mode.CONSULTATION));
        boutonModifier.addActionListener(e -> ouvrirFiche(patientSelectionne(), PatientFormDialog.Mode.MODIFICATION));
        boutonDossier.addActionListener(e -> ouvrirDossier());
        actions.add(boutonVoir);
        if (peutGerer) {
            actions.add(boutonModifier);
        }
        actions.add(boutonDossier);
        barre.add(actions, BorderLayout.EAST);

        JPanel tout = new JPanel(new BorderLayout());
        tout.setOpaque(false);
        tout.add(entete, BorderLayout.NORTH);
        tout.add(barre, BorderLayout.SOUTH);
        return tout;
    }

    private JPanel creerTableau() {
        Theme.styliserTableau(tableau);
        tableau.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                actualiserBoutons();
                selectionChangee();
            }
        });
        // Le tableau occupe toute la zone visible : un clic sous la dernière ligne tombe dans le tableau.
        tableau.setFillsViewportHeight(true);
        tableau.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (tableau.rowAtPoint(e.getPoint()) < 0) {
                    tableau.clearSelection(); // clic (ou double-clic) dans une zone vide : désélection
                } else if (e.getClickCount() == 2 && patientSelectionne() != null) {
                    ouvrirDossier();
                }
            }
        });
        precedent.addActionListener(e -> rechercher(page - 1));
        suivant.addActionListener(e -> rechercher(page + 1));
        JPanel pagination = new JPanel(new BorderLayout());
        pagination.setOpaque(false);
        pagination.add(compteur, BorderLayout.WEST);
        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        boutons.setOpaque(false);
        boutons.add(precedent);
        boutons.add(suivant);
        pagination.add(boutons, BorderLayout.EAST);

        JPanel carte = Theme.carte();
        carte.setLayout(new BorderLayout(0, 10));
        carte.add(Theme.defilement(tableau), BorderLayout.CENTER);
        carte.add(pagination, BorderLayout.SOUTH);
        return carte;
    }

    private JPanel creerApercu() {
        titreApercu.setFont(Theme.police(Font.BOLD, 15));
        titreApercu.setForeground(Theme.TEXTE);
        texteApercu.setEditable(false);
        texteApercu.setLineWrap(true);
        texteApercu.setWrapStyleWord(true);
        texteApercu.setOpaque(false);
        texteApercu.setFont(Theme.police(Font.PLAIN, 13));
        texteApercu.setForeground(Theme.TEXTE_SECONDAIRE);

        JPanel carte = Theme.carte();
        carte.setLayout(new BorderLayout(0, 10));
        carte.setPreferredSize(new Dimension(300, 0));
        JPanel haut = new JPanel();
        haut.setLayout(new BoxLayout(haut, BoxLayout.Y_AXIS));
        haut.setOpaque(false);
        haut.add(Theme.sousTitre("Aperçu du dossier"));
        haut.add(titreApercu);
        carte.add(haut, BorderLayout.NORTH);
        carte.add(texteApercu, BorderLayout.CENTER);

        JPanel conteneur = new JPanel(new BorderLayout());
        conteneur.setOpaque(false);
        conteneur.setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 0));
        conteneur.add(carte, BorderLayout.CENTER);
        return conteneur;
    }

    /**
     * Échap : désélectionner et vider la recherche (la liste entière revient).
     * F5 : rafraîchir. Un clic sur le fond de l'écran désélectionne aussi.
     */
    private void installerRaccourcis() {
        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "echap");
        getActionMap().put("echap", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                echap();
            }
        });
        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_F5, 0), "rafraichir");
        getActionMap().put("rafraichir", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                rafraichir();
            }
        });
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                tableau.clearSelection(); // clic sur le fond de l'écran, hors des boutons et du tableau
            }
        });
    }

    /** Échap : plus de patient sélectionné ; si une recherche est en cours, elle est vidée. */
    private void echap() {
        tableau.clearSelection();
        if (!recherche.getText().isBlank()) {
            recherche.setText("");
            rechercher(1);
        }
    }

    /** Relit la page affichée, avec la même recherche ; le patient sélectionné le reste s'il est encore là. */
    private void rafraichir() {
        PatientDto choisi = patientSelectionne();
        idAReselectionner = choisi == null ? null : choisi.idPatient();
        rechercher(page);
    }

    // ------------------------------------------------------------------ recherche (thread)

    /**
     * Lit une page de patients dans un SwingWorker.
     * doInBackground() s'exécute dans un thread d'arrière-plan : l'écran reste utilisable.
     * done() s'exécute ensuite dans le thread de l'interface (EDT) : lui seul modifie le tableau.
     */
    private void rechercher(int pageDemandee) {
        if (rechercheEnCours != null) {
            rechercheEnCours.cancel(false); // une nouvelle recherche remplace l'ancienne
        }
        String motCle = recherche.getText();
        compteur.setText("Recherche en cours…");
        precedent.setEnabled(false);
        suivant.setEnabled(false);

        SwingWorker<Resultat<PatientPageDto>, Void> travail = new SwingWorker<>() {
            @Override
            protected Resultat<PatientPageDto> doInBackground() {
                return controller.listerPage(pageDemandee, TAILLE_PAGE, motCle);
            }

            @Override
            protected void done() {
                if (isCancelled()) {
                    return; // une recherche plus récente a été lancée
                }
                try {
                    afficherPage(get());
                } catch (InterruptedException | ExecutionException e) {
                    Messages.erreur(PatientsView.this, "Erreur pendant la recherche des patients.");
                }
            }
        };
        rechercheEnCours = travail;
        travail.execute();
    }

    private void afficherPage(Resultat<PatientPageDto> resultat) {
        if (!resultat.succes()) {
            compteur.setText(" ");
            Messages.erreur(this, resultat.message());
            return;
        }
        PatientPageDto p = resultat.valeur();
        page = p.page();
        nombrePages = p.nombrePages();
        modele.remplir(p.patients());
        compteur.setText(p.total() + " patient(s) · page " + page + " / " + nombrePages);
        precedent.setEnabled(page > 1);
        suivant.setEnabled(page < nombrePages);
        if (p.total() == 1) {
            // Un seul patient trouvé : il est sélectionné et son dossier s'affiche dans l'aperçu.
            tableau.setRowSelectionInterval(0, 0);
        } else if (idAReselectionner != null) {
            // Après « Rafraîchir » : on garde le patient sélectionné s'il est toujours sur la page.
            for (int ligne = 0; ligne < modele.getRowCount(); ligne++) {
                if (idAReselectionner.equals(modele.patientA(ligne).idPatient())) {
                    int vue = tableau.convertRowIndexToView(ligne);
                    tableau.setRowSelectionInterval(vue, vue);
                }
            }
        }
        idAReselectionner = null;
        actualiserBoutons();
    }

    // ------------------------------------------------------------------ aperçu du dossier (thread)

    private void selectionChangee() {
        // 1) Le chargement précédent (s'il tourne encore) ne nous intéresse plus.
        if (apercuEnCours != null) {
            apercuEnCours.cancel(false);
            apercuEnCours = null;
        }
        numeroApercu++;
        PatientDto patient = patientSelectionne();
        if (patient == null) {
            afficherAucuneSelection(); // désélection : l'aperçu est vidé tout de suite
            return;
        }
        // 2) Nouveau chargement pour le patient sélectionné.
        int monNumero = numeroApercu;
        titreApercu.setText(patient.nomComplet());
        texteApercu.setText("Chargement du dossier…");

        SwingWorker<String, Void> travail = new SwingWorker<>() {
            @Override
            protected String doInBackground() {
                return texteDuDossier(patient);
            }

            @Override
            protected void done() {
                // Ignoré si annulé ou si un autre patient a été choisi entre-temps.
                if (isCancelled() || monNumero != numeroApercu) {
                    return;
                }
                try {
                    texteApercu.setText(get());
                } catch (InterruptedException | ExecutionException e) {
                    texteApercu.setText("Erreur pendant la lecture du dossier.");
                }
            }
        };
        apercuEnCours = travail;
        travail.execute();
    }

    /** Exécuté en arrière-plan : lit le dossier (et les antécédents pour le médecin) et prépare le texte. */
    private String texteDuDossier(PatientDto patient) {
        Resultat<DossierMedicalDto> dossier = dossierController.trouverParPatient(patient.idPatient());
        if (!dossier.succes()) {
            return dossier.message();
        }
        DossierMedicalDto d = dossier.valeur();
        StringBuilder texte = new StringBuilder();
        texte.append("Dossier N° ").append(d.numero()).append('\n');
        texte.append("CIN : ").append(patient.cin()).append('\n');
        texte.append("Médecin traitant : ")
                .append(d.nomMedecinTraitant() == null ? "aucun" : d.nomMedecinTraitant()).append('\n');
        if (voitAntecedents) {
            Resultat<List<AntecedentDto>> antecedents = antecedentController.listerDuPatient(patient.idPatient());
            if (antecedents.succes()) {
                texte.append("\nAntécédents (").append(antecedents.valeur().size()).append(") :\n");
                for (AntecedentDto a : antecedents.valeur()) {
                    texte.append("  • ").append(a.nom()).append('\n');
                }
            }
        }
        texte.append("\nDouble-clic ou « Dossier médical » pour ouvrir le dossier complet.");
        return texte.toString();
    }

    private void afficherAucuneSelection() {
        titreApercu.setText("Aucun patient sélectionné");
        texteApercu.setText("Cliquez sur un patient de la liste, ou recherchez-le, pour voir son dossier.");
    }

    // ------------------------------------------------------------------ actions

    private PatientDto patientSelectionne() {
        int ligne = tableau.getSelectedRow();
        return ligne < 0 ? null : modele.patientA(tableau.convertRowIndexToModel(ligne));
    }

    private void actualiserBoutons() {
        boolean selection = patientSelectionne() != null;
        boutonVoir.setEnabled(selection);
        boutonModifier.setEnabled(selection);
        boutonDossier.setEnabled(selection);
    }

    private void ouvrirDossier() {
        PatientDto patient = patientSelectionne();
        if (patient != null) {
            new DossierMedicalDialog(SwingUtilities.getWindowAncestor(this), contexte, patient).setVisible(true);
            selectionChangee(); // le médecin traitant ou les antécédents ont pu changer
        }
    }

    private void ouvrirFiche(PatientDto patient, PatientFormDialog.Mode mode) {
        if (mode != PatientFormDialog.Mode.CREATION && patient == null) {
            return;
        }
        PatientFormDialog dialogue = new PatientFormDialog(SwingUtilities.getWindowAncestor(this),
                controller, patient, mode);
        dialogue.setVisible(true);
        if (dialogue.estEnregistre()) {
            rechercher(page);
        }
    }
}
