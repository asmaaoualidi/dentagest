package com.dentagest.ui.consultation;

import com.dentagest.config.ApplicationContext;
import com.dentagest.dto.consultation.ConsultationDto;
import com.dentagest.dto.patient.PatientDto;
import com.dentagest.service.api.DossierLookup;
import com.dentagest.ui.controller.ActController;
import com.dentagest.ui.controller.CertificatController;
import com.dentagest.ui.controller.ConsultationController;
import com.dentagest.ui.controller.MedicamentController;
import com.dentagest.ui.controller.OrdonnanceController;
import com.dentagest.ui.controller.PatientController;
import com.dentagest.ui.controller.Resultat;
import com.dentagest.ui.theme.BoutonArrondi;
import com.dentagest.ui.theme.Messages;
import com.dentagest.ui.theme.Theme;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

/**
 * Écran E-05 Consultation (BF-15 à BF-17, BF-19, BF-20, BF-22, BF-23). Réservé au médecin.
 *
 * On choisit un patient, on voit les consultations de son dossier, puis pour la consultation
 * sélectionnée : ses actes et son total (recalculé automatiquement), et les boutons
 * « Établir ordonnance », « Établir certificat » et « Ordonnances et certificats » (PDF).
 *
 * Le dossier médical de Mohamed pourra ouvrir cet écran directement avec afficherDossier(...).
 */
public class ConsultationsView extends JPanel {

    private static final long serialVersionUID = 1L;

    private final ConsultationController consultations;
    private final ActController actes;
    private final MedicamentController medicaments;
    private final OrdonnanceController ordonnances;
    private final CertificatController certificats;
    private final PatientController patients;
    private final DossierLookup dossiers;

    private final JComboBox<PatientDto> choixPatient = new JComboBox<>();
    private final ConsultationTableModel modeleConsultations = new ConsultationTableModel();
    private final JTable tableConsultations = new JTable(modeleConsultations);
    private final ConsultationActeTableModel modeleActes = new ConsultationActeTableModel();
    private final JTable tableActes = new JTable(modeleActes);
    private final JTextArea resume = new JTextArea(4, 30);
    private final JLabel total = new JLabel("Total : -");
    private final JLabel compteur = Theme.sousTitre(" ");

    private final BoutonArrondi boutonNouvelle = new BoutonArrondi("+ Nouvelle consultation", BoutonArrondi.Style.PRINCIPAL);
    private final BoutonArrondi boutonModifier = new BoutonArrondi("Modifier", BoutonArrondi.Style.SECONDAIRE);
    private final BoutonArrondi boutonAjouterActe = new BoutonArrondi("Ajouter un acte", BoutonArrondi.Style.SECONDAIRE);
    private final BoutonArrondi boutonRetirerActe = new BoutonArrondi("Retirer l'acte", BoutonArrondi.Style.SECONDAIRE);
    private final BoutonArrondi boutonDocuments = new BoutonArrondi("Ordonnances / Certificats ", BoutonArrondi.Style.PRINCIPAL);
    private final JPopupMenu menuDocuments = new JPopupMenu();
    private final BoutonArrondi boutonTerminer = new BoutonArrondi("Terminer", BoutonArrondi.Style.PRINCIPAL);
    /** Vrai si la consultation sélectionnée est terminée (non modifiable). */
    private boolean terminee;

    private Long idDossier;
    private String nomPatient = "";
    private ConsultationDto courante;

    public ConsultationsView(ApplicationContext contexte) {
        super(new BorderLayout(0, 16));
        this.consultations = contexte.getConsultationController();
        this.actes = contexte.getActController();
        this.medicaments = contexte.getMedicamentController();
        this.ordonnances = contexte.getOrdonnanceController();
        this.certificats = contexte.getCertificatController();
        this.patients = contexte.getPatientController();
        this.dossiers = contexte.getDossierLookup();

        setBackground(Theme.FOND);
        setBorder(BorderFactory.createEmptyBorder(26, 30, 26, 30));
        add(creerEnTete(), BorderLayout.NORTH);
        add(creerCentre(), BorderLayout.CENTER);
        add(creerActions(), BorderLayout.SOUTH);
        chargerPatients();
        actualiserBoutons();
    }

    // ------------------------------------------------------------------ construction

    private JPanel creerEnTete() {
        JPanel titres = new JPanel();
        titres.setLayout(new BoxLayout(titres, BoxLayout.Y_AXIS));
        titres.setOpaque(false);
        titres.add(Theme.titre("Consultations"));
        titres.add(Theme.sousTitre("Choisissez un patient, puis réalisez la consultation et ses actes"));

        Theme.styliserListe(choixPatient);
        Rendus.texte(choixPatient, p -> p.nomComplet() + "  (" + p.cin() + ")");
        choixPatient.addActionListener(e -> patientChoisi());
        JPanel ligne = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        ligne.setOpaque(false);
        ligne.setBorder(BorderFactory.createEmptyBorder(14, 0, 0, 0));
        ligne.add(choixPatient);

        JPanel entete = new JPanel(new BorderLayout());
        entete.setOpaque(false);
        entete.add(titres, BorderLayout.NORTH);
        entete.add(ligne, BorderLayout.SOUTH);
        return entete;
    }

    private JPanel creerCentre() {
        // Gauche : consultations du dossier
        Theme.styliserTableau(tableConsultations);
        tableConsultations.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                consultationChoisie();
            }
        });
        JPanel gauche = Theme.carte();
        gauche.setLayout(new BorderLayout(0, 10));
        gauche.add(Theme.defilement(tableConsultations), BorderLayout.CENTER);
        gauche.add(compteur, BorderLayout.SOUTH);

        // Droite : détail (diagnostic, remarque, actes, total)
        resume.setEditable(false);
        resume.setLineWrap(true);
        resume.setWrapStyleWord(true);
        resume.setOpaque(false);
        resume.setFont(Theme.police(Font.PLAIN, 13));
        Theme.styliserTableau(tableActes);
        tableActes.getSelectionModel().addListSelectionListener(e -> actualiserBoutons());
        total.setFont(Theme.police(Font.BOLD, 16));
        total.setForeground(Theme.BLEU);
        JPanel droite = Theme.carte();
        droite.setLayout(new BorderLayout(0, 10));
        droite.add(resume, BorderLayout.NORTH);
        droite.add(Theme.defilement(tableActes), BorderLayout.CENTER);
        droite.add(total, BorderLayout.SOUTH);

        JPanel centre = new JPanel(new GridLayout(1, 2, 16, 0));
        centre.setOpaque(false);
        centre.add(gauche);
        centre.add(droite);
        return centre;
    }

    private JPanel creerActions() {
        boutonNouvelle.addActionListener(e -> nouvelle());
        boutonModifier.addActionListener(e -> modifier());
        boutonAjouterActe.addActionListener(e -> ajouterActe());
        boutonRetirerActe.addActionListener(e -> retirerActe());
        ajouterChoix("Établir ordonnance", this::etablirOrdonnance);
        ajouterChoix("Établir certificat", this::etablirCertificat);
        menuDocuments.addSeparator();
        ajouterChoix("Voir et exporter en PDF", this::voirDocuments);
        // La liste s'ouvre au-dessus du bouton, car il est en bas de la fenêtre.
        boutonDocuments.addActionListener(e -> menuDocuments.show(boutonDocuments, 0,
                -menuDocuments.getPreferredSize().height));
        boutonTerminer.addActionListener(e -> terminer());
        JPanel actions = new JPanel(new GridLayout(0, 3, 10, 10));
        actions.setOpaque(false);
        for (BoutonArrondi b : List.of(boutonNouvelle, boutonModifier, boutonAjouterActe, boutonRetirerActe,
                boutonDocuments, boutonTerminer)) {
            actions.add(b);
        }
        return actions;
    }

    private void ajouterChoix(String texte, Runnable action) {
        JMenuItem choix = new JMenuItem(texte);
        choix.setFont(Theme.police(Font.PLAIN, 14));
        choix.addActionListener(e -> action.run());
        menuDocuments.add(choix);
    }

    // ------------------------------------------------------------------ chargement

    private void chargerPatients() {
        Resultat<List<PatientDto>> resultat = patients.rechercher("");
        choixPatient.removeAllItems();
        if (resultat.succes()) {
            resultat.valeur().forEach(choixPatient::addItem);
            choixPatient.setSelectedIndex(-1);
        } else {
            Messages.erreur(this, resultat.message());
        }
    }

    /** Point d'entrée pour le dossier médical complet (Mohamed) : affiche directement un dossier. */
    public void afficherDossier(Long idDossierAffiche, String nomPatientAffiche) {
        this.idDossier = idDossierAffiche;
        this.nomPatient = nomPatientAffiche == null ? "" : nomPatientAffiche;
        chargerConsultations();
    }

    /**
     * Ajout de Sara (fenêtre du dossier médical) : le patient est déjà choisi dans « Patients »,
     * donc la liste déroulante des patients est masquée et seules ses consultations sont affichées.
     */
    public void afficherDossierDuPatient(Long idDossierAffiche, String nomPatientAffiche) {
        choixPatient.setVisible(false);
        choixPatient.getParent().getParent().setVisible(false);
        setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        afficherDossier(idDossierAffiche, nomPatientAffiche);
        while (menuDocuments.getComponentCount() > 2) {
            menuDocuments.remove(2);
        }
    }

    private void patientChoisi() {
        PatientDto patient = (PatientDto) choixPatient.getSelectedItem();
        if (patient == null) {
            return;
        }
        Long dossier = dossiers.idDossierDuPatient(patient.idPatient());
        if (dossier == null) {
            idDossier = null;
            modeleConsultations.remplir(new ArrayList<>());
            courante = null;
            afficherDetail(null);
            compteur.setText("Ce patient n'a pas encore de dossier médical.");
            actualiserBoutons();
            return;
        }
        afficherDossier(dossier, patient.nomComplet());
    }

    private void chargerConsultations() {
        Resultat<List<ConsultationDto>> resultat = consultations.listerParDossier(idDossier);
        if (resultat.succes()) {
            modeleConsultations.remplir(resultat.valeur());
            compteur.setText(resultat.valeur().size() + " consultation(s)");
        } else {
            modeleConsultations.remplir(new ArrayList<>());
            Messages.erreur(this, resultat.message());
        }
        courante = null;
        afficherDetail(null);
        actualiserBoutons();
    }

    private void consultationChoisie() {
        int ligne = tableConsultations.getSelectedRow();
        if (ligne < 0) {
            courante = null;
            afficherDetail(null);
        } else {
            Long id = modeleConsultations.consultationA(tableConsultations.convertRowIndexToModel(ligne))
                    .idConsultation();
            rechargerCourante(id);
        }
        actualiserBoutons();
    }

    private void rechargerCourante(Long id) {
        Resultat<ConsultationDto> resultat = consultations.trouver(id);
        if (resultat.succes()) {
            courante = resultat.valeur();
            afficherDetail(courante);
        } else {
            courante = null;
            afficherDetail(null);
            Messages.erreur(this, resultat.message());
        }
    }

    private void afficherDetail(ConsultationDto c) {
        terminee = false;
        if (c == null) {
            resume.setText("Sélectionnez une consultation.");
            modeleActes.remplir(new ArrayList<>());
            total.setText("Total : -");
            return;
        }
        resume.setText("Diagnostic : " + (c.diagnostic() == null ? "-" : c.diagnostic())
                + "\nRemarque : " + (c.remarque() == null ? "-" : c.remarque()));
        Resultat<Boolean> etat = consultations.estTerminee(c.idConsultation());
        // En cas d'erreur de lecture, on bloque la modification par prudence.
        terminee = !etat.succes() || etat.valeur();
        if (etat.succes() && terminee) {
            resume.append("\nConsultation terminée (non modifiable)");
        }
        modeleActes.remplir(c.actes());
        total.setText("Total : " + c.total().toPlainString() + " MAD");
    }

    /** Met à jour la ligne de la consultation dans le tableau sans perdre la sélection. */
    private void actualiserApresChangement(ConsultationDto maj) {
        Long id = maj.idConsultation();
        chargerConsultationsEnGardant(id);
    }

    private void chargerConsultationsEnGardant(Long idASelectionner) {
        Resultat<List<ConsultationDto>> resultat = consultations.listerParDossier(idDossier);
        if (!resultat.succes()) {
            Messages.erreur(this, resultat.message());
            return;
        }
        modeleConsultations.remplir(resultat.valeur());
        compteur.setText(resultat.valeur().size() + " consultation(s)");
        for (int i = 0; i < resultat.valeur().size(); i++) {
            if (resultat.valeur().get(i).idConsultation().equals(idASelectionner)) {
                tableConsultations.setRowSelectionInterval(i, i);
                return;
            }
        }
        courante = null;
        afficherDetail(null);
        actualiserBoutons();
    }

    private void actualiserBoutons() {
        boolean dossier = idDossier != null;
        boolean consultation = courante != null;
        boolean acte = tableActes.getSelectedRow() >= 0;
        boutonNouvelle.setEnabled(dossier);
        boutonModifier.setEnabled(consultation && !terminee);
        boutonAjouterActe.setEnabled(consultation && !terminee);
        boutonRetirerActe.setEnabled(consultation && acte && !terminee);
        boutonTerminer.setEnabled(consultation && !terminee);
        boutonDocuments.setEnabled(consultation);
    }

    // ------------------------------------------------------------------ actions

    private void nouvelle() {
        ConsultationFormDialog d = new ConsultationFormDialog(SwingUtilities.getWindowAncestor(this),
                consultations, idDossier, null, ConsultationFormDialog.Mode.CREATION, actes);
        d.setVisible(true);
        if (d.getResultat() != null) {
            chargerConsultationsEnGardant(d.getResultat().idConsultation());
        }
    }

    private void modifier() {
        ConsultationFormDialog d = new ConsultationFormDialog(SwingUtilities.getWindowAncestor(this),
                consultations, idDossier, courante, ConsultationFormDialog.Mode.MODIFICATION, actes);
        d.setVisible(true);
        if (d.getResultat() != null) {
            actualiserApresChangement(d.getResultat());
        }
    }

    private void ajouterActe() {
        ActeRealiseDialog d = new ActeRealiseDialog(SwingUtilities.getWindowAncestor(this),
                consultations, actes, courante.idConsultation());
        d.setVisible(true);
        if (d.getResultat() != null) {
            actualiserApresChangement(d.getResultat());
        }
    }

    private void retirerActe() {
        int ligne = tableActes.getSelectedRow();
        if (ligne < 0) {
            return;
        }
        var acte = modeleActes.acteA(tableActes.convertRowIndexToModel(ligne));
        if (!Messages.confirmer(this, "Retirer l'acte « " + acte.nomAct() + " » de la consultation ?")) {
            return;
        }
        Resultat<ConsultationDto> resultat = consultations.retirerActe(courante.idConsultation(),
                acte.idConsultationActe());
        if (resultat.succes()) {
            actualiserApresChangement(resultat.valeur());
        } else {
            Messages.erreur(this, resultat.message());
        }
    }

    private void etablirOrdonnance() {
        OrdonnanceDialog d = new OrdonnanceDialog(SwingUtilities.getWindowAncestor(this), ordonnances,
                medicaments, courante.idConsultation());
        d.setVisible(true);
        if (d.getResultat() != null) {
            Messages.information(this, "L'ordonnance a été enregistrée. Elle est disponible dans "
                    + "« Ordonnances et certificats » pour l'export PDF.");
        }
    }

    private void etablirCertificat() {
        CertificatDialog d = new CertificatDialog(SwingUtilities.getWindowAncestor(this), certificats,
                courante.idConsultation());
        d.setVisible(true);
        if (d.getResultat() != null) {
            Messages.information(this, "Le certificat a été enregistré. Il est disponible dans "
                    + "« Ordonnances et certificats » pour l'export PDF.");
        }
    }

    private void terminer() {
        if (!Messages.confirmer(this, "Terminer la consultation ? Elle ne sera plus modifiable.")) {
            return;
        }
        Resultat<Boolean> resultat = consultations.terminer(courante.idConsultation());
        if (resultat.succes()) {
            chargerConsultationsEnGardant(courante.idConsultation());
        } else {
            Messages.erreur(this, resultat.message());
        }
    }

    private void voirDocuments() {
        new DocumentsDialog(SwingUtilities.getWindowAncestor(this), ordonnances, certificats,
                courante.idConsultation(), nomPatient).setVisible(true);
    }
}