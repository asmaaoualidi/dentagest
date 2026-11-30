package com.dentagest.ui.view;

import com.dentagest.domain.Facture;
import com.dentagest.domain.ModePaiement;
import com.dentagest.domain.Paiement;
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
import javax.swing.JComponent;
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
import javax.swing.filechooser.FileNameExtensionFilter;

/** Vue Facture et paiement : aucun accès à la base, aucune règle métier. */
public class FacturePaiementPanel extends JPanel {

    private final JTextField txtConsultation = new JTextField(8);
    private final JButton btnEtablir = new JButton("Établir la facture");
    private final JTextField txtIdFacture = new JTextField(8);
    private final JButton btnOuvrir = new JButton("Ouvrir");

    private final JLabel lblNumero = valeur();
    private final JLabel lblMontant = valeur();
    private final JLabel lblStatut = valeur();
    private final JLabel lblPaye = valeur();
    private final JLabel lblReste = valeur();

    private final JTextField txtMontantPaiement = new JTextField(10);
    private final JComboBox<ModePaiement> cbMode = new JComboBox<>(ModePaiement.values());
    private final JButton btnPayer = new JButton("Enregistrer le paiement");
    private final JButton btnPdf = new JButton("Exporter en PDF");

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
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JLabel titre = new JLabel("Facture et paiement");
        titre.setFont(titre.getFont().deriveFont(Font.BOLD, 20f));
        titre.setForeground(new Color(0x1565C0));

        // Zone du haut : établir ou ouvrir une facture
        JPanel recherche = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 4, 4, 8);
        g.anchor = GridBagConstraints.WEST;
        g.gridy = 0;
        g.gridx = 0; recherche.add(new JLabel("N° de consultation *"), g);
        g.gridx = 1; recherche.add(txtConsultation, g);
        g.gridx = 2; recherche.add(btnEtablir, g);
        g.gridy = 1;
        g.gridx = 0; recherche.add(new JLabel("ou N° de facture existante"), g);
        g.gridx = 1; recherche.add(txtIdFacture, g);
        g.gridx = 2; recherche.add(btnOuvrir, g);

        JPanel haut = new JPanel(new BorderLayout(0, 8));
        haut.add(titre, BorderLayout.NORTH);
        haut.add(recherche, BorderLayout.CENTER);

        // Cartes : numéro, montant, statut, payé, reste
        JPanel cartes = new JPanel(new GridLayout(1, 5, 8, 0));
        cartes.add(carte("Facture", lblNumero));
        cartes.add(carte("Montant total", lblMontant));
        cartes.add(carte("Statut", lblStatut));
        cartes.add(carte("Déjà payé", lblPaye));
        cartes.add(carte("Reste à payer", lblReste));

        // Formulaire de paiement
        JPanel paiement = new JPanel(new GridBagLayout());
        paiement.setBorder(BorderFactory.createTitledBorder("Nouveau paiement"));
        GridBagConstraints p = new GridBagConstraints();
        p.insets = new Insets(4, 6, 4, 8);
        p.anchor = GridBagConstraints.WEST;
        p.gridy = 0;
        p.gridx = 0; paiement.add(new JLabel("Montant (MAD) *"), p);
        p.gridx = 1; paiement.add(txtMontantPaiement, p);
        p.gridx = 2; paiement.add(new JLabel("Mode *"), p);
        p.gridx = 3; paiement.add(cbMode, p);
        p.gridx = 4; paiement.add(btnPayer, p);
        p.gridx = 5; paiement.add(btnPdf, p);

        JTable table = new JTable(modelePaiements);
        table.setRowHeight(24);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createTitledBorder("Historique des paiements"));

        JPanel centre = new JPanel(new BorderLayout(0, 8));
        centre.add(cartes, BorderLayout.NORTH);
        centre.add(paiement, BorderLayout.CENTER);

        JPanel milieu = new JPanel(new BorderLayout(0, 8));
        milieu.add(centre, BorderLayout.NORTH);
        milieu.add(scroll, BorderLayout.CENTER);

        progression.setIndeterminate(true);
        progression.setVisible(false);
        JPanel bas = new JPanel(new BorderLayout(10, 0));
        bas.add(lblMessage, BorderLayout.CENTER);
        bas.add(progression, BorderLayout.EAST);

        add(haut, BorderLayout.NORTH);
        add(milieu, BorderLayout.CENTER);
        add(bas, BorderLayout.SOUTH);

        btnPayer.setEnabled(false);
        btnPdf.setEnabled(false); // activé quand une facture est affichée// activé quand une facture est affichée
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
        lblStatut.setText(String.valueOf(f.getStatut()));
        lblPaye.setText(f.getMontant().subtract(reste) + " MAD");
        lblReste.setText(reste + " MAD");
        lblReste.setForeground(reste.signum() == 0 ? new Color(0x2E7D32) : new Color(0xC62828));

        modelePaiements.setRowCount(0);
        for (Paiement p : paiements) {
            modelePaiements.addRow(new Object[]{p.getDatePaiement(), p.getMontant(), p.getModePaiement()});
        }
        btnPayer.setEnabled(reste.signum() > 0);
        btnPdf.setEnabled(true);// facture soldée : plus de paiement possible
    }

    public void viderPaiement() {
        txtMontantPaiement.setText("");
    }

    public void message(String texte, boolean succes) {
        lblMessage.setText(texte);
        lblMessage.setForeground(succes ? new Color(0x2E7D32) : new Color(0xC62828));
    }

    public void setChargement(boolean enCours) {
        btnEtablir.setEnabled(!enCours);
        btnOuvrir.setEnabled(!enCours);
        if (enCours) {
            btnPayer.setEnabled(false); // pas de double clic pendant l'enregistrement
        }
        progression.setVisible(enCours);
    }

    // ---- Outils de mise en page
    private static JLabel valeur() {
        JLabel l = new JLabel("—", SwingConstants.CENTER);
        l.setFont(l.getFont().deriveFont(Font.BOLD, 16f));
        return l;
    }

    private static JPanel carte(String titre, JLabel valeur) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xB0BEC5)),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)));
        JLabel t = new JLabel(titre, SwingConstants.CENTER);
        t.setForeground(Color.GRAY);
        p.add(t, BorderLayout.NORTH);
        p.add((JComponent) valeur, BorderLayout.CENTER);
        return p;
    }
    /** Après une erreur : le bouton Payer reste utilisable tant qu'un reste à payer est affiché. */
    public void reactiverPaiementSiPossible() {
        btnPayer.setEnabled(!lblReste.getText().startsWith("0.00"));
    }
    /** Fenêtre « Enregistrer sous » : retourne le fichier choisi, ou null si l'utilisateur annule. */
    public File choisirFichierPdf(String nomPropose) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Exporter la facture en PDF");
        chooser.setFileFilter(new FileNameExtensionFilter("Fichier PDF (*.pdf)", "pdf"));
        chooser.setSelectedFile(new File(nomPropose));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return null;
        }
        File f = chooser.getSelectedFile();
        if (!f.getName().toLowerCase().endsWith(".pdf")) {
            f = new File(f.getParentFile(), f.getName() + ".pdf");
        }
        return f;
    }
}
