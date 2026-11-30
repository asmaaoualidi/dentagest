package com.dentagest.ui.view;

import com.dentagest.dto.ResumeCaisseDto;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

/** Vue Caisse : aucun accès à la base, aucune règle métier. */
public class CaissePanel extends JPanel {

    private final JLabel lblSolde = valeur();
    private final JLabel lblEntrees = valeur();
    private final JLabel lblSorties = valeur();
    private final JLabel lblMessage = new JLabel(" ");
    private final JButton btnActualiser = new JButton("Actualiser");
    private final JProgressBar progression = new JProgressBar();
    private final DefaultTableModel modele = new DefaultTableModel(
            new Object[]{"Type", "Montant (MAD)", "Libellé"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    public CaissePanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JLabel titre = new JLabel("Caisse du cabinet");
        titre.setFont(titre.getFont().deriveFont(Font.BOLD, 20f));
        titre.setForeground(new Color(0x1565C0));

        JPanel cartes = new JPanel(new GridLayout(1, 3, 10, 0));
        cartes.add(carte("Solde", lblSolde));
        cartes.add(carte("Entrées (paiements)", lblEntrees));
        cartes.add(carte("Sorties (dépenses)", lblSorties));

        JPanel haut = new JPanel(new BorderLayout(0, 10));
        haut.add(titre, BorderLayout.NORTH);
        haut.add(cartes, BorderLayout.CENTER);
        add(haut, BorderLayout.NORTH);

        JTable table = new JTable(modele);
        table.setRowHeight(24);
        table.setAutoCreateRowSorter(false); // l'ordre du journal vient de la base
        add(new JScrollPane(table), BorderLayout.CENTER);

        progression.setIndeterminate(true);
        progression.setVisible(false);
        JPanel bas = new JPanel(new BorderLayout(10, 0));
        bas.add(lblMessage, BorderLayout.CENTER);
        JPanel droite = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        droite.add(progression);
        droite.add(btnActualiser);
        bas.add(droite, BorderLayout.EAST);
        add(bas, BorderLayout.SOUTH);
    }

    public void setOnActualiser(Runnable action) {
        btnActualiser.addActionListener(e -> action.run());
    }

    /** Désactive le bouton et affiche la barre de progression pendant le chargement. */
    public void setChargement(boolean enCours) {
        btnActualiser.setEnabled(!enCours);
        progression.setVisible(enCours);
        if (enCours) {
            lblMessage.setText("Chargement…");
            lblMessage.setForeground(Color.DARK_GRAY);
        }
    }

    public void afficher(ResumeCaisseDto r) {
        String solde = String.valueOf(r.getCaisse().getSolde());
        lblSolde.setText(solde + " MAD");
        lblSolde.setForeground(solde.startsWith("-") ? new Color(0xC62828) : new Color(0x2E7D32));
        lblEntrees.setText(r.getEntrees() + " MAD");
        lblSorties.setText(r.getSorties() + " MAD");

        modele.setRowCount(0);
        for (var m : r.getJournal()) {
            modele.addRow(new Object[]{m.getType(), m.getMontant(), m.getLibelle()});
        }

        if (r.isCoherent()) {
            lblMessage.setText("Caisse cohérente : solde = entrées − sorties.");
            lblMessage.setForeground(new Color(0x2E7D32));
        } else {
            lblMessage.setText("Incohérence détectée entre le solde et les mouvements.");
            lblMessage.setForeground(new Color(0xC62828));
        }
    }

    public void afficherErreur(String message) {
        lblMessage.setText(message);
        lblMessage.setForeground(new Color(0xC62828));
    }

    private static JLabel valeur() {
        JLabel l = new JLabel("—", SwingConstants.CENTER);
        l.setFont(l.getFont().deriveFont(Font.BOLD, 22f));
        return l;
    }

    private static JPanel carte(String titre, JLabel valeur) {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xB0BEC5)),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));
        JLabel t = new JLabel(titre, SwingConstants.CENTER);
        t.setForeground(Color.GRAY);
        p.add(t, BorderLayout.NORTH);
        p.add(valeur, BorderLayout.CENTER);
        return p;
    }
}
