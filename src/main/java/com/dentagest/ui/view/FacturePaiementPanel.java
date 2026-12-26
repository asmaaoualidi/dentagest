package com.dentagest.ui.view;

import com.dentagest.domain.Facture;
import com.dentagest.domain.ModePaiement;
import com.dentagest.domain.Paiement;
import com.dentagest.ui.Theme;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import java.io.File;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;

/** Vue Facture et paiement : aucun accès à la base, aucune règle métier. */
public class FacturePaiementPanel extends JPanel {

    private final JTextField txtConsultation = new JTextField(8);
    private final JButton btnEtablir = Theme.bouton("Établir la facture", true);
    private final JTextField txtIdFacture = new JTextField(8);
    private final JButton btnOuvrir = Theme.bouton("Ouvrir", false);

    private final JLabel lblNumero = valeur();
    private final JLabel lblMontant = valeur();
    private final JLabel lblStatut = valeur();
    private final JLabel lblPaye = valeur();
    private final JLabel lblReste = valeur();

    private final JTextField txtMontantPaiement = new JTextField(10);
    private final JComboBox<ModePaiement> cbMode = new JComboBox<>(ModePaiement.values());
    private final JButton btnPayer = Theme.bouton("Enregistrer le paiement", true);
    private final JButton btnPdf = Theme.bouton("Exporter en PDF", false);

    private boolean factureAffichee = false;
    private JPanel zoneSaisieManuelle;

    private final DefaultTableModel modelePaiements = new DefaultTableModel(
            new Object[]{"Date", "Montant (MAD)", "Mode de paiement"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JLabel lblMessage = new JLabel(" ");
    private final JProgressBar progression = new JProgressBar();

    public FacturePaiementPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JLabel titre = Theme.titre("Facture et paiement");

        // Zone du haut : établir ou ouvrir une facture
        JPanel recherche = new JPanel(new GridBagLayout());
        recherche.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 4, 4, 10);
        g.anchor = GridBagConstraints.WEST;
        g.gridy = 0;
        g.gridx = 0; recherche.add(new JLabel("N° de consultation *"), g);
        g.gridx = 1; recherche.add(txtConsultation, g);
        g.gridx = 2; recherche.add(btnEtablir, g);
        g.gridy = 1;
        g.gridx = 0; recherche.add(new JLabel("ou N° de facture existante"), g);
        g.gridx = 1; recherche.add(txtIdFacture, g);
        g.gridx = 2; recherche.add(btnOuvrir, g);

        zoneSaisieManuelle = recherche;

        JPanel haut = new JPanel(new BorderLayout(0, 8));
        haut.setOpaque(false);
        haut.add(titre, BorderLayout.NORTH);
        haut.add(recherche, BorderLayout.CENTER);

        // Cartes : numéro, montant, statut, payé, reste
        JPanel cartes = new JPanel(new GridLayout(1, 5, 10, 0));
        cartes.setOpaque(false);
        cartes.add(Theme.carte("Facture", lblNumero));
        cartes.add(Theme.carte("Montant total", lblMontant));
        cartes.add(Theme.carte("Statut", lblStatut));
        cartes.add(Theme.carte("Déjà payé", lblPaye));
        cartes.add(Theme.carte("Reste à payer", lblReste));

        // Formulaire de paiement + export PDF
        JPanel paiement = new JPanel(new GridBagLayout());
        paiement.setBackground(Theme.BLANC);
        paiement.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(0xD0D7DE)), "Nouveau paiement"));
        GridBagConstraints p = new GridBagConstraints();
        p.insets = new Insets(6, 8, 6, 10);
        p.anchor = GridBagConstraints.WEST;
        p.gridy = 0;
        p.gridx = 0; paiement.add(new JLabel("Montant (MAD) *"), p);
        p.gridx = 1; paiement.add(txtMontantPaiement, p);
        p.gridx = 2; paiement.add(new JLabel("Mode *"), p);
        p.gridx = 3; paiement.add(cbMode, p);
        p.gridx = 4; paiement.add(btnPayer, p);
        p.gridx = 5; paiement.add(btnPdf, p);

        JTable table = Theme.tableau(modelePaiements);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(0xD0D7DE)), "Historique des paiements"));

        JPanel centre = new JPanel(new BorderLayout(0, 10));
        centre.setOpaque(false);
        centre.add(cartes, BorderLayout.NORTH);
        centre.add(paiement, BorderLayout.CENTER);

        JPanel milieu = new JPanel(new BorderLayout(0, 10));
        milieu.setOpaque(false);
        milieu.add(centre, BorderLayout.NORTH);
        milieu.add(scroll, BorderLayout.CENTER);

        progression.setIndeterminate(true);
        progression.setVisible(false);
        JPanel bas = new JPanel(new BorderLayout(10, 0));
        bas.setOpaque(false);
        bas.add(lblMessage, BorderLayout.CENTER);
        bas.add(progression, BorderLayout.EAST);

        add(haut, BorderLayout.NORTH);
        add(milieu, BorderLayout.CENTER);
        add(bas, BorderLayout.SOUTH);

        btnPayer.setEnabled(false); // activé quand une facture avec un reste à payer est affichée
        btnPdf.setEnabled(false);   // activé quand une facture est affichée
    }

    /**
     * Mode « dossier du patient » : on cache la saisie des numéros de consultation et de facture,
     * car la facture est choisie dans la liste du dossier.
     */
    public void masquerSaisieManuelle() {
        zoneSaisieManuelle.setVisible(false);
    }

    // ---- Abonnements des boutons (appelés par le contrôleur)
    public void setOnEtablir(Runnable a) { btnEtablir.addActionListener(e -> a.run()); }
    public void setOnOuvrir(Runnable a) { btnOuvrir.addActionListener(e -> a.run()); }
    public void setOnPayer(Runnable a) { btnPayer.addActionListener(e -> a.run()); }
    public void setOnPdf(Runnable a) { btnPdf.addActionListener(e -> a.run()); }

    // ---- Lecture des champs (texte brut : la validation est faite par le contrôleur)
    public String getConsultationTexte() { return txtConsultation.getText().trim(); }
    public String getIdFactureTexte() { return txtIdFacture.getText().trim(); }
    public String getMontantTexte() { return txtMontantPaiement.getText().trim(); }
    public ModePaiement getMode() { return (ModePaiement) cbMode.getSelectedItem(); }

    // ---- Affichage
    public void afficher(Facture f, BigDecimal reste, List<Paiement> paiements) {
        lblNumero.setText(String.valueOf(f.getNumero()));
        lblMontant.setText(f.getMontant() + " MAD");

        String statut = String.valueOf(f.getStatut());
        lblStatut.setText(statut);
        lblStatut.setIcon(Theme.pastille(Theme.couleurStatut(statut)));
        lblStatut.setIconTextGap(8);

        lblPaye.setText(f.getMontant().subtract(reste) + " MAD");
        lblReste.setText(reste + " MAD");
        lblReste.setForeground(reste.signum() == 0 ? Theme.VERT : Theme.ROUGE);

        modelePaiements.setRowCount(0);
        for (Paiement pa : paiements) {
            modelePaiements.addRow(new Object[]{pa.getDatePaiement(), pa.getMontant(), pa.getModePaiement()});
        }
        factureAffichee = true;
        btnPayer.setEnabled(reste.signum() > 0); // facture soldée : plus de paiement possible
        btnPdf.setEnabled(true);
    }

    public void viderPaiement() {
        txtMontantPaiement.setText("");

    }
    /**
     * Ouvre la boîte « Enregistrer sous ». Retourne le fichier .pdf choisi,
     * ou null si l'utilisateur annule (ou refuse d'écraser un fichier existant).
     */
    public File choisirFichierPdf(String nomSuggere) {
        JFileChooser choix = new JFileChooser();
        choix.setDialogTitle("Enregistrer la facture en PDF");
        choix.setSelectedFile(new File(nomSuggere));
        choix.setFileFilter(new FileNameExtensionFilter("Fichier PDF (*.pdf)", "pdf"));
        if (choix.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return null;
        }
        File fichier = choix.getSelectedFile();
        if (!fichier.getName().toLowerCase().endsWith(".pdf")) {
            fichier = new File(fichier.getParentFile(), fichier.getName() + ".pdf");
        }
        if (fichier.exists()) {
            int reponse = JOptionPane.showConfirmDialog(this,
                    "Le fichier « " + fichier.getName() + " » existe déjà. Le remplacer ?",
                    "Confirmation", JOptionPane.YES_NO_OPTION);
            if (reponse != JOptionPane.YES_OPTION) {
                return null;
            }
        }
        return fichier;
    }

    /** Après une erreur : le bouton Payer reste utilisable tant qu'un reste à payer est affiché. */
    public void reactiverPaiementSiPossible() {
        btnPayer.setEnabled(!lblReste.getText().startsWith("0.00"));
    }

    public void message(String texte, boolean succes) {
        lblMessage.setText(texte);
        lblMessage.setForeground(succes ? Theme.VERT : Theme.ROUGE);
    }

    public void setChargement(boolean enCours) {
        btnEtablir.setEnabled(!enCours);
        btnOuvrir.setEnabled(!enCours);
        btnPdf.setEnabled(!enCours && factureAffichee);
        if (enCours) {
            btnPayer.setEnabled(false); // pas de double clic pendant l'enregistrement
        }
        progression.setVisible(enCours);
    }

    // ---- Outil de mise en page
    private static JLabel valeur() {
        JLabel l = new JLabel("—", SwingConstants.CENTER);
        l.setFont(l.getFont().deriveFont(Font.BOLD, 16f));
        return l;
    }
}