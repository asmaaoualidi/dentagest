package com.dentagest.ui.dossier;

import com.dentagest.config.ApplicationContext;
import com.dentagest.dto.antecedent.AntecedentDto;
import com.dentagest.dto.dossier.DossierMedicalDto;
import com.dentagest.dto.dossier.MedecinChoixDto;
import com.dentagest.dto.patient.PatientDto;
import com.dentagest.dto.rendezvous.RendezVousDossierDto;
import com.dentagest.securite.ControleAcces;
import com.dentagest.securite.Droit;
import com.dentagest.securite.UtilisateurCourant;
import com.dentagest.ui.antecedent.PatientAntecedentsDialog;
import com.dentagest.ui.consultation.ConsultationsView;
import com.dentagest.ui.controller.AntecedentController;
import com.dentagest.ui.controller.DossierMedicalController;
import com.dentagest.ui.controller.Resultat;
import com.dentagest.ui.controller.FacturesDossierController;
import com.dentagest.ui.controller.RendezVousLectureController;
import com.dentagest.ui.theme.BoutonArrondi;
import com.dentagest.ui.theme.Messages;
import com.dentagest.ui.theme.Theme;
import com.dentagest.ui.view.FacturesDossierPanel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Window;
import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.SwingWorker;
import com.dentagest.ui.consultation.DocumentsPanel;
/**
 * Fenêtre du dossier médical d'un patient (BF-09), ouverte depuis l'écran « Patients ».
 * Comme MedicalRecordPanel du code du professeur : en-tête du dossier, fiche du patient,
 * puis des onglets (« volets ») : Antécédents, Observations, Rendez-vous, Consultations, Factures.
 *
 * Droits (BNF-02) :
 *   - secrétaire : partie administrative seulement (numéro, date, fiche, médecin traitant)
 *                  + volets Rendez-vous (Droit.RENDEZ_VOUS) et Factures (Droit.FACTURES) ;
 *   - médecin    : tout le dossier (+ volet Factures si le droit FACTURES lui est donné).
 *
 * Le chargement se fait dans un SwingWorker (un thread en arrière-plan) pour que la fenêtre
 * s'affiche tout de suite avec « Chargement… » au lieu de rester figée.
 */
public class DossierMedicalDialog extends JDialog {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final ApplicationContext contexte;
    private final DossierMedicalController controller;
    private final AntecedentController antecedentController;
    private final PatientDto patient;
    private final boolean peutChoisirMedecin;
    private final boolean voitAntecedents;
    private final boolean gereDossier;
    private final boolean voitConsultations;
    private final boolean voitFactures;
    private final boolean voitRendezVous;
    private final RendezVousLectureController rendezVousController;
    private final RendezVousDossierTableModel modeleRendezVous = new RendezVousDossierTableModel();
    private final JLabel messageRendezVous = Theme.sousTitre("Chargement…");

    private final JLabel numero = Theme.titre("Dossier médical");
    private final JLabel dateCreation = Theme.sousTitre("Chargement…");
    private final JComboBox<MedecinChoixDto> choixMedecin = new JComboBox<>();
    private final JLabel medecinLecture = new JLabel("—");
    private final BoutonArrondi enregistrerMedecin = new BoutonArrondi("Enregistrer", BoutonArrondi.Style.SECONDAIRE);
    private final DefaultListModel<String> modeleAntecedents = new DefaultListModel<>();
    private final JTextArea observations = new JTextArea(8, 40);
    private final JTabbedPane volets = new JTabbedPane();

    private DossierMedicalDto dossier;

    public DossierMedicalDialog(Window parent, ApplicationContext contexte, PatientDto patient) {
        super(parent, "Dossier médical — " + patient.nomComplet(), ModalityType.APPLICATION_MODAL);
        this.contexte = contexte;
        this.controller = contexte.getDossierMedicalController();
        this.antecedentController = contexte.getAntecedentController();
        this.patient = patient;
        ControleAcces acces = contexte.getControleAcces();
        this.peutChoisirMedecin = acces.peutGerer(Droit.PATIENTS);
        this.voitAntecedents = acces.peutConsulter(Droit.ANTECEDENTS);
        this.gereDossier = acces.peutGerer(Droit.DOSSIER_MEDICAL);
        this.voitConsultations = acces.peutConsulter(Droit.CONSULTATIONS);
        this.voitFactures = acces.peutConsulter(Droit.FACTURES);
        this.voitRendezVous = acces.peutConsulter(Droit.RENDEZ_VOUS);
        this.rendezVousController = contexte.getRendezVousLectureController();

        JPanel contenu = new JPanel(new BorderLayout(0, 14));
        contenu.setBackground(Theme.FOND);
        contenu.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        contenu.add(creerEnTete(), BorderLayout.NORTH);
        contenu.add(creerCentre(), BorderLayout.CENTER);

        BoutonArrondi fermer = new BoutonArrondi("Fermer", BoutonArrondi.Style.SECONDAIRE);
        fermer.addActionListener(e -> dispose());
        JPanel bas = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        bas.setOpaque(false);
        bas.add(fermer);
        contenu.add(bas, BorderLayout.SOUTH);

        setContentPane(contenu);
        java.awt.Rectangle ecran = java.awt.GraphicsEnvironment
                .getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setSize(new Dimension(Math.min(1200, ecran.width), ecran.height));
        setLocationRelativeTo(parent);
        charger();
    }

    // ------------------------------------------------------------------ construction

    private JPanel creerEnTete() {
        JPanel titres = new JPanel();
        titres.setLayout(new BoxLayout(titres, BoxLayout.Y_AXIS));
        titres.setOpaque(false);
        titres.add(numero);
        titres.add(dateCreation);

        // Fiche du patient (partie administrative, visible par les deux rôles)
        JPanel fiche = new JPanel(new GridLayout(0, 4, 14, 6));
        fiche.setOpaque(false);
        fiche.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));
        ajouterInfo(fiche, "Patient", patient.nomComplet());
        ajouterInfo(fiche, "CIN", patient.cin());
        ajouterInfo(fiche, "Né(e) le", age(patient.dateNaissance()));
        ajouterInfo(fiche, "Sexe", patient.sexe() == null ? "—" : patient.sexe().getLibelle());
        ajouterInfo(fiche, "Téléphone", vide(patient.telephone()));
        ajouterInfo(fiche, "Adresse", vide(patient.adresse()));

        // Médecin traitant (CA-09)
        JPanel medecin = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        medecin.setOpaque(false);
        medecin.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));
        JLabel libelle = new JLabel("Médecin traitant :");
        libelle.setFont(Theme.police(Font.BOLD, 13));
        medecin.add(libelle);
        if (peutChoisirMedecin) {
            Theme.styliserListe(choixMedecin);
            choixMedecin.setRenderer(new DefaultListCellRenderer() {
                private static final long serialVersionUID = 1L;

                @Override
                public Component getListCellRendererComponent(JList<?> liste, Object valeur, int index,
                                                              boolean selection, boolean focus) {
                    return super.getListCellRendererComponent(liste, valeur == null ? "Aucun" : valeur.toString(),
                            index, selection, focus);
                }
            });
            choixMedecin.setEnabled(false);
            enregistrerMedecin.setEnabled(false);
            enregistrerMedecin.addActionListener(e -> enregistrerMedecin());
            medecin.add(choixMedecin);
            medecin.add(enregistrerMedecin);
        } else {
            medecin.add(medecinLecture);
        }

        JPanel carte = Theme.carte();
        carte.setLayout(new BorderLayout());
        carte.add(titres, BorderLayout.NORTH);
        carte.add(fiche, BorderLayout.CENTER);
        carte.add(medecin, BorderLayout.SOUTH);
        volets.addChangeListener(e -> {
            int i = volets.getSelectedIndex();
            String onglet = i < 0 ? "" : volets.getTitleAt(i);
            boolean complet = !onglet.equals("Consultations") && !onglet.equals("Factures")
                    && !onglet.equals("Ordonnances et certificats");
            fiche.setVisible(complet);
            medecin.setVisible(complet);
            carte.revalidate();
        });
        return carte;
    }

    private JComponent creerCentre() {
        if (!voitAntecedents && !gereDossier && !voitConsultations && !voitFactures && !voitRendezVous) {
            // Secrétaire : pas de données médicales (BNF-02).
            JPanel carte = Theme.carte();
            carte.setLayout(new BorderLayout());
            JLabel note = Theme.sousTitre("Les données médicales (antécédents, observations, consultations) "
                    + "sont réservées au médecin.");
            carte.add(note, BorderLayout.NORTH);
            return carte;
        }
        volets.setFont(Theme.police(Font.PLAIN, 13));
        if (voitAntecedents) {
            volets.addTab("Antécédents", creerVoletAntecedents());
        }
        if (gereDossier) {
            volets.addTab("Observations", creerVoletObservations());
        }
        if (voitRendezVous) {
            volets.addTab("Rendez-vous", creerVoletRendezVous());
        }
        if (voitConsultations) {
            // Le volet est rempli après le chargement (il faut connaître le numéro du dossier).
            JPanel attente = new JPanel(new BorderLayout());
            attente.add(Theme.sousTitre("Chargement…"), BorderLayout.NORTH);
            volets.addTab("Consultations", attente);
        }
        if (voitConsultations) {
            volets.addTab("Ordonnances et certificats", new JPanel());
        }
        if (voitFactures) {
            // Volet ajouté à côté de « Consultations » : rempli après le chargement (il faut le numéro du dossier).
            JPanel attenteFactures = new JPanel(new BorderLayout());
            attenteFactures.add(Theme.sousTitre("Chargement…"), BorderLayout.NORTH);
            volets.addTab("Factures", attenteFactures);
        }
        return volets;
    }

    private JPanel creerVoletAntecedents() {
        JList<String> liste = new JList<>(modeleAntecedents);
        liste.setFont(Theme.police(Font.PLAIN, 14));
        JPanel panneau = new JPanel(new BorderLayout(0, 10));
        panneau.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        panneau.add(Theme.defilement(liste), BorderLayout.CENTER);
        BoutonArrondi gerer = new BoutonArrondi("Gérer les antécédents", BoutonArrondi.Style.SECONDAIRE);
        gerer.addActionListener(e -> {
            new PatientAntecedentsDialog(this, antecedentController, patient).setVisible(true);
            remplirAntecedents(antecedentController.listerDuPatient(patient.idPatient()));
        });
        JPanel bas = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        bas.setOpaque(false);
        bas.add(gerer);
        panneau.add(bas, BorderLayout.SOUTH);
        return panneau;
    }

    /** BF-10 : rendez-vous du patient, en lecture seule (on les planifie dans l'écran Agenda). */
    private JPanel creerVoletRendezVous() {
        JTable tableau = new JTable(modeleRendezVous);
        Theme.styliserTableau(tableau);
        JPanel panneau = new JPanel(new BorderLayout(0, 10));
        panneau.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        panneau.add(messageRendezVous, BorderLayout.NORTH);
        panneau.add(Theme.defilement(tableau), BorderLayout.CENTER);
        return panneau;
    }

    private JPanel creerVoletObservations() {
        observations.setLineWrap(true);
        observations.setWrapStyleWord(true);
        observations.setFont(Theme.police(Font.PLAIN, 14));
        observations.setEnabled(false);
        JPanel panneau = new JPanel(new BorderLayout(0, 10));
        panneau.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        panneau.add(Theme.sousTitre("Remarques générales du médecin sur le patient"), BorderLayout.NORTH);
        panneau.add(Theme.defilement(observations), BorderLayout.CENTER);
        BoutonArrondi enregistrer = new BoutonArrondi("Enregistrer les observations", BoutonArrondi.Style.PRINCIPAL);
        enregistrer.addActionListener(e -> enregistrerObservations());
        JPanel bas = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        bas.setOpaque(false);
        bas.add(enregistrer);
        panneau.add(bas, BorderLayout.SOUTH);
        return panneau;
    }

    // ------------------------------------------------------------------ chargement (thread)

    /** Ce que le thread d'arrière-plan rapporte à l'écran. */
    private record Donnees(Resultat<DossierMedicalDto> dossier, Resultat<List<MedecinChoixDto>> medecins,
                           Resultat<List<AntecedentDto>> antecedents,
                           Resultat<List<RendezVousDossierDto>> rendezVous) {
    }

    /**
     * doInBackground() : dans un autre thread, lit la base (peut prendre du temps).
     * done()           : de retour dans le thread de l'interface (EDT), remplit les composants.
     */
    private void charger() {
        new SwingWorker<Donnees, Void>() {
            @Override
            protected Donnees doInBackground() {
                Resultat<DossierMedicalDto> d = controller.trouverParPatient(patient.idPatient());
                Resultat<List<MedecinChoixDto>> m = peutChoisirMedecin ? controller.listerMedecins() : null;
                Resultat<List<AntecedentDto>> a = voitAntecedents
                        ? antecedentController.listerDuPatient(patient.idPatient()) : null;
                Resultat<List<RendezVousDossierDto>> r = voitRendezVous
                        ? rendezVousController.listerDuPatient(patient.idPatient()) : null;
                return new Donnees(d, m, a, r);
            }

            @Override
            protected void done() {
                try {
                    afficher(get());
                } catch (InterruptedException | ExecutionException e) {
                    dateCreation.setText("Erreur pendant le chargement du dossier.");
                }
            }
        }.execute();
    }

    private void afficher(Donnees donnees) {
        if (!donnees.dossier().succes()) {
            dateCreation.setText(donnees.dossier().message());
            return;
        }
        afficherDossier(donnees.dossier().valeur());
        if (donnees.medecins() != null && donnees.medecins().succes()) {
            choixMedecin.removeAllItems();
            choixMedecin.addItem(null); // « aucun médecin traitant »
            for (MedecinChoixDto m : donnees.medecins().valeur()) {
                choixMedecin.addItem(m);
                if (m.idMedecin().equals(dossier.idMedecinTraitant())) {
                    choixMedecin.setSelectedItem(m);
                }
            }
            choixMedecin.setEnabled(true);
            enregistrerMedecin.setEnabled(true);
        }
        if (donnees.antecedents() != null) {
            remplirAntecedents(donnees.antecedents());
        }
        if (donnees.rendezVous() != null) {
            remplirRendezVous(donnees.rendezVous());
        }
        if (voitConsultations) {
            // Écran d'Asmaa, affiché pour ce dossier seulement (la liste des patients y est masquée).
            ConsultationsView vue = new ConsultationsView(contexte);
            vue.afficherDossierDuPatient(dossier.idDossier(), patient.nomComplet());
            volets.setComponentAt(volets.indexOfTab("Consultations"), vue);
        }
        if (voitConsultations) {
            DocumentsPanel documents = new DocumentsPanel(contexte.getConsultationController(),
                    contexte.getOrdonnanceController(), contexte.getCertificatController(),
                    dossier.idDossier(), patient.nomComplet());
            volets.setComponentAt(volets.indexOfTab("Ordonnances et certificats"), documents);
            volets.addChangeListener(e -> {
                if (volets.getSelectedComponent() == documents) {
                    documents.charger();
                }
            });
        }
        if (voitFactures) {
            // Factures de CE patient : liste, facturation d'une consultation, paiement, PDF.
            FacturesDossierPanel vueFactures = new FacturesDossierPanel();
            new FacturesDossierController(vueFactures, contexte.factureService(), contexte.paiementService(),
                    UtilisateurCourant.getRole().name(), dossier.idDossier());
            volets.setComponentAt(volets.indexOfTab("Factures"), vueFactures);
        }
    }

    private void remplirRendezVous(Resultat<List<RendezVousDossierDto>> resultat) {
        if (!resultat.succes()) {
            messageRendezVous.setText(resultat.message());
            return;
        }
        modeleRendezVous.remplir(resultat.valeur());
        int nombre = resultat.valeur().size();
        messageRendezVous.setText(nombre == 0
                ? "Aucun rendez-vous pour ce patient. On les planifie dans l'écran Agenda et rendez-vous."
                : nombre + " rendez-vous, du plus récent au plus ancien. On les planifie dans l'écran Agenda.");
    }

    private void afficherDossier(DossierMedicalDto d) {
        this.dossier = d;
        numero.setText("Dossier médical N° " + d.numero());
        dateCreation.setText("Créé le " + d.dateCreation().format(FORMAT_DATE));
        medecinLecture.setText(d.nomMedecinTraitant() == null ? "Aucun" : d.nomMedecinTraitant());
        observations.setText(d.observations() == null ? "" : d.observations());
        observations.setEnabled(true);
    }

    private void remplirAntecedents(Resultat<List<AntecedentDto>> resultat) {
        modeleAntecedents.clear();
        if (!resultat.succes()) {
            modeleAntecedents.addElement(resultat.message());
            return;
        }
        List<String> lignes = new ArrayList<>();
        for (AntecedentDto a : resultat.valeur()) {
            lignes.add(a.nom() + "  (" + a.categorie().getLibelle() + ")");
        }
        if (lignes.isEmpty()) {
            lignes.add("Aucun antécédent enregistré.");
        }
        lignes.forEach(modeleAntecedents::addElement);
    }

    // ------------------------------------------------------------------ actions

    private void enregistrerMedecin() {
        MedecinChoixDto choisi = (MedecinChoixDto) choixMedecin.getSelectedItem();
        Resultat<DossierMedicalDto> resultat = controller.choisirMedecinTraitant(patient.idPatient(),
                choisi == null ? null : choisi.idMedecin());
        if (resultat.succes()) {
            afficherDossier(resultat.valeur());
            Messages.information(this, resultat.message());
        } else {
            Messages.erreur(this, resultat.message());
        }
    }

    private void enregistrerObservations() {
        Resultat<DossierMedicalDto> resultat = controller.modifierObservations(patient.idPatient(),
                observations.getText());
        if (resultat.succes()) {
            afficherDossier(resultat.valeur());
            Messages.information(this, resultat.message());
        } else {
            Messages.erreur(this, resultat.message());
        }
    }

    // ------------------------------------------------------------------ outils

    private static void ajouterInfo(JPanel panneau, String libelle, String valeur) {
        JLabel l = new JLabel(libelle);
        l.setFont(Theme.police(Font.PLAIN, 12));
        l.setForeground(Theme.TEXTE_SECONDAIRE);
        JLabel v = new JLabel(valeur);
        v.setFont(Theme.police(Font.BOLD, 13));
        v.setForeground(Theme.TEXTE);
        panneau.add(l);
        panneau.add(v);
    }

    private static String vide(String texte) {
        return texte == null || texte.isBlank() ? "—" : texte;
    }

    private static String age(LocalDate naissance) {
        if (naissance == null) {
            return "—";
        }
        int ans = Period.between(naissance, LocalDate.now()).getYears();
        return naissance.format(FORMAT_DATE) + " (" + ans + " ans)";
    }
}
