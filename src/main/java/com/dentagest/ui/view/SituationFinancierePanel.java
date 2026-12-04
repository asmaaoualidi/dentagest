package com.dentagest.ui.view;

import com.dentagest.domain.Facture;
import com.dentagest.domain.Paiement;
import com.dentagest.domain.SituationFinanciere;
import com.dentagest.dto.SituationDetailDto;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

/** Vue Situation financière d'un patient : aucun accès à la base, aucune règle métier. */
public class SituationFinancierePanel extends JPanel {

    private final JTextField txtDossier = new JTextField(8);
    private final JButton btnConsulter = new JButton("Consulter");

    private final JLabel lblTotal = valeur();
    private final JLabel lblPaye = valeur();
    private final JLabel lblCredit = valeur();
    private final JLabel lblStatut = valeur();

    private final DefaultTableModel modeleFactures = new DefaultTableModel(
            new Object[]{"N°", "Numéro", "Date", "Montant (MAD)", "Statut"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final DefaultTableModel modelePaiements = new DefaultTableModel(
            new Object[]{"N°", "Date", "Montant (MAD)", "Mode de paiement", "Facture"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JLabel lblMessage = new JLabel(" ");
    private final JProgressBar progression = new JProgressBar();

    public SituationFinancierePanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JLabel titre = new JLabel("Situation financière d'un patient");
        titre.setFont(titre.getFont().deriveFont(Font.BOLD, 20f));
        titre.setForeground(new Color(0x1565C0));

        JPanel recherche = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        recherche.add(new JLabel("N° de dossier médical *"));
        recherche.add(txtDossier);
        recherche.add(btnConsulter);

        JPanel haut = new JPanel(new BorderLayout(0, 8));
        haut.add(titre, BorderLayout.NORTH);
        haut.add(recherche, BorderLayout.CENTER);

        JPanel cartes = new JPanel(new GridLayout(1, 4, 8, 0));
        cartes.add(carte("Total facturé", lblTotal));
        cartes.add(carte("Total payé", lblPaye));
        cartes.add(carte("Crédit restant", lblCredit));
        cartes.add(carte("Statut", lblStatut));

        JTable tableFactures = new JTable(modeleFactures);
        tableFactures.setRowHeight(24);
        JScrollPane scrollFactures = new JScrollPane(tableFactures);
        scrollFactures.setBorder(BorderFactory.createTitledBorder("Factures"));

        JTable tablePaiements = new JTable(modelePaiements);
        tablePaiements.setRowHeight(24);
        JScrollPane scrollPaiements = new JScrollPane(tablePaiements);
        scrollPaiements.setBorder(BorderFactory.createTitledBorder("Paiements"));

        JPanel tableaux = new JPanel(new GridLayout(2, 1, 0, 8));
        tableaux.add(scrollFactures);
        tableaux.add(scrollPaiements);

        JPanel milieu = new JPanel(new BorderLayout(0, 8));
        milieu.add(cartes, BorderLayout.NORTH);
        milieu.add(tableaux, BorderLayout.CENTER);

        progression.setIndeterminate(true);
        progression.setVisible(false);
        JPanel bas = new JPanel(new BorderLayout(10, 0));
        bas.add(lblMessage, BorderLayout.CENTER);
        bas.add(progression, BorderLayout.EAST);

        add(haut, BorderLayout.NORTH);
        add(milieu, BorderLayout.CENTER);
        add(bas, BorderLayout.SOUTH);

        // Entrée dans le champ = clic sur Consulter
        txtDossier.addActionListener(e -> btnConsulter.doClick());
    }

    // ---- Abonnement du bouton (appelé par le contrôleur)
    public void setOnConsulter(Runnable a) { btnConsulter.addActionListener(e -> a.run()); }

    // ---- Lecture du champ (texte brut : la validation est faite par le contrôleur)
    public String getDossierTexte() { return txtDossier.getText().trim(); }

    // ---- Affichage
    public void afficher(SituationDetailDto d) {
        modeleFactures.setRowCount(0);
        modelePaiements.setRowCount(0);

        SituationFinanciere s = d.getSituation();
        if (s == null) {
            lblTotal.setText("—");
            lblPaye.setText("—");
            lblCredit.setText("—");
            lblStatut.setText("—");
            lblCredit.setForeground(Color.BLACK);
            return;
        }

        lblTotal.setText(s.getMontantTotal() + " MAD");
        lblPaye.setText(s.getMontantPaye() + " MAD");
        lblCredit.setText(s.getCredit() + " MAD");
        lblStatut.setText(String.valueOf(s.getStatut()));
        boolean credit = s.getCredit() != null && s.getCredit().signum() > 0;
        lblCredit.setForeground(credit ? new Color(0xC62828) : new Color(0x2E7D32));

        if (d.getFactures() != null) {
            for (Facture f : d.getFactures()) {
                modeleFactures.addRow(new Object[]{
                        f.getIdFacture(), f.getNumero(), f.getDateFacture(), f.getMontant(), f.getStatut()});
            }
        }
        if (d.getPaiements() != null) {
            for (Paiement p : d.getPaiements()) {
                modelePaiements.addRow(new Object[]{
                        p.getIdPaiement(), p.getDatePaiement(), p.getMontant(),
                        p.getModePaiement(), p.getIdFacture()});
            }
        }
    }

    public void message(String texte, boolean succes) {
        lblMessage.setText(texte);
        lblMessage.setForeground(succes ? new Color(0x2E7D32) : new Color(0xC62828));
    }

    public void setChargement(boolean enCours) {
        btnConsulter.setEnabled(!enCours);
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
}