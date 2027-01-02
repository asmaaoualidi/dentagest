package com.dentagest.ui.devis;

import com.dentagest.config.ApplicationContext;
import com.dentagest.dto.catalogue.ActDto;
import com.dentagest.dto.patient.PatientDto;
import com.dentagest.pdf.LogoPdf;
import com.dentagest.pdf.PdfDocumentGenerator;
import com.dentagest.ui.controller.Resultat;
import com.dentagest.ui.theme.BoutonArrondi;
import com.dentagest.ui.theme.Messages;
import com.dentagest.ui.theme.Theme;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.File;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;

/**
 * Page « Devis » : estimation du prix des soins pour un patient, exportée en PDF.
 * Le devis n'est pas enregistré dans la base et ne crée aucune facture.
 */
public class DevisView extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter JOUR = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final int VALIDITE_JOURS = 30;

    private record Ligne(ActDto acte, int quantite) {
        BigDecimal montant() {
            return acte.prixBase().multiply(BigDecimal.valueOf(quantite));
        }
    }

    private final transient ApplicationContext contexte;
    private final JComboBox<PatientDto> choixPatient = new JComboBox<>();
    private final JComboBox<ActDto> choixActe = new JComboBox<>();
    private final JSpinner quantite = new JSpinner(new SpinnerNumberModel(1, 1, 32, 1));
    private final DefaultTableModel modele = new DefaultTableModel(
            new Object[]{"Acte", "Prix unitaire", "Quantité", "Montant"}, 0) {
        private static final long serialVersionUID = 1L;

        @Override
        public boolean isCellEditable(int ligne, int colonne) {
            return false;
        }
    };
    private final JTable tableau = new JTable(modele);
    private final JLabel total = new JLabel();
    private final transient List<Ligne> lignes = new ArrayList<>();

    public DevisView(ApplicationContext contexte) {
        super(new BorderLayout(0, 16));
        this.contexte = contexte;
        setBackground(Theme.FOND);
        setBorder(BorderFactory.createEmptyBorder(22, 26, 22, 26));

        Theme.styliserListe(choixPatient);
        Theme.styliserListe(choixActe);
        choixPatient.setRenderer(rendu("Choisissez un patient"));
        choixActe.setRenderer(rendu("Choisissez un acte"));

        BoutonArrondi ajouter = new BoutonArrondi("Ajouter l'acte", BoutonArrondi.Style.PRINCIPAL);
        ajouter.addActionListener(e -> ajouter());
        JPanel saisie = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        saisie.setOpaque(false);
        saisie.add(choixPatient);
        saisie.add(choixActe);
        saisie.add(new JLabel("Qté"));
        saisie.add(quantite);
        saisie.add(ajouter);

        JPanel haut = new JPanel(new BorderLayout(0, 10));
        haut.setOpaque(false);
        haut.add(Theme.titre("Devis"), BorderLayout.NORTH);
        haut.add(saisie, BorderLayout.SOUTH);
        add(haut, BorderLayout.NORTH);

        Theme.styliserTableau(tableau);
        JPanel carte = Theme.carte();
        carte.setLayout(new BorderLayout(0, 10));
        carte.add(Theme.defilement(tableau), BorderLayout.CENTER);
        total.setFont(Theme.police(Font.BOLD, 18));
        total.setForeground(Theme.BLEU);
        total.setHorizontalAlignment(JLabel.RIGHT);
        carte.add(total, BorderLayout.SOUTH);
        add(carte, BorderLayout.CENTER);

        BoutonArrondi retirer = new BoutonArrondi("Retirer la ligne", BoutonArrondi.Style.SECONDAIRE);
        retirer.addActionListener(e -> retirer());
        BoutonArrondi vider = new BoutonArrondi("Nouveau devis", BoutonArrondi.Style.SECONDAIRE);
        vider.addActionListener(e -> {
            lignes.clear();
            choixPatient.setSelectedIndex(-1);
            actualiser();
        });
        BoutonArrondi exporter = new BoutonArrondi("Exporter en PDF", BoutonArrondi.Style.PRINCIPAL);
        exporter.addActionListener(e -> exporter());
        JPanel bas = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        bas.setOpaque(false);
        bas.add(retirer);
        bas.add(vider);
        bas.add(exporter);
        add(bas, BorderLayout.SOUTH);
        actualiser();
    }

    private static DefaultListCellRenderer rendu(String vide) {
        return new DefaultListCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getListCellRendererComponent(JList<?> liste, Object v, int i, boolean s, boolean f) {
                String texte = vide;
                if (v instanceof PatientDto p) {
                    texte = p.nomComplet() + " (" + p.cin() + ")";
                } else if (v instanceof ActDto a) {
                    texte = a.nom() + " - " + prix(a.prixBase());
                }
                return super.getListCellRendererComponent(liste, texte, i, s, f);
            }
        };
    }

    /** Appelé à chaque ouverture de la page : patients et actes relus, le devis en cours est conservé. */
    public void charger() {
        PatientDto ancien = (PatientDto) choixPatient.getSelectedItem();
        Resultat<List<PatientDto>> patients = contexte.getPatientController().rechercher("");
        Resultat<List<ActDto>> actes = contexte.getActController().lister();
        if (!patients.succes() || !actes.succes()) {
            Messages.erreur(this, patients.succes() ? actes.message() : patients.message());
            return;
        }
        choixPatient.removeAllItems();
        patients.valeur().forEach(choixPatient::addItem);
        choixPatient.setSelectedIndex(-1);
        if (ancien != null) {
            for (PatientDto p : patients.valeur()) {
                if (p.idPatient().equals(ancien.idPatient())) {
                    choixPatient.setSelectedItem(p);
                }
            }
        }
        choixActe.removeAllItems();
        actes.valeur().forEach(choixActe::addItem);
        choixActe.setSelectedIndex(-1);
    }

    private void ajouter() {
        ActDto acte = (ActDto) choixActe.getSelectedItem();
        if (acte == null) {
            Messages.information(this, "Choisissez d'abord un acte.");
            return;
        }
        lignes.add(new Ligne(acte, (Integer) quantite.getValue()));
        quantite.setValue(1);
        actualiser();
    }

    private void retirer() {
        int ligne = tableau.getSelectedRow();
        if (ligne < 0) {
            Messages.information(this, "Sélectionnez d'abord une ligne.");
            return;
        }
        lignes.remove(ligne);
        actualiser();
    }

    private void actualiser() {
        modele.setRowCount(0);
        for (Ligne l : lignes) {
            modele.addRow(new Object[]{l.acte().nom(), prix(l.acte().prixBase()), l.quantite(), prix(l.montant())});
        }
        total.setText("Total : " + prix(total()));
    }

    private BigDecimal total() {
        return lignes.stream().map(Ligne::montant).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private static String prix(BigDecimal montant) {
        return String.format(Locale.FRANCE, "%.2f DH", montant);
    }

    private void exporter() {
        PatientDto patient = (PatientDto) choixPatient.getSelectedItem();
        if (patient == null || lignes.isEmpty()) {
            Messages.information(this, "Choisissez un patient et ajoutez au moins un acte.");
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("devis_" + patient.nom() + "_" + LocalDate.now() + ".pdf"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File fichier = chooser.getSelectedFile();
        if (!fichier.getName().toLowerCase().endsWith(".pdf")) {
            fichier = new File(fichier.getParentFile(), fichier.getName() + ".pdf");
        }
        Map<String, String> infos = new LinkedHashMap<>();
        infos.put("Patient", patient.nomComplet());
        infos.put("CIN", patient.cin());
        infos.put("Date", LocalDate.now().format(JOUR));
        List<List<String>> corps = new ArrayList<>();
        for (Ligne l : lignes) {
            corps.add(List.of(l.acte().nom(), prix(l.acte().prixBase()), String.valueOf(l.quantite()),
                    prix(l.montant())));
        }
        try {
            PdfDocumentGenerator.generer(fichier, contexte.getCabinetService().getEnTeteDocuments(), LogoPdf.png(),
                    "DEVIS", infos, List.of("Acte", "Prix unitaire", "Quantité", "Montant"), corps,
                    "Total : " + prix(total()) + "\nDevis valable " + VALIDITE_JOURS
                            + " jours. Ce document n'est pas une facture.");
            Messages.information(this, "Devis exporté : " + fichier.getName());
        } catch (RuntimeException e) {
            Messages.erreur(this, e.getMessage());
        }
    }
}