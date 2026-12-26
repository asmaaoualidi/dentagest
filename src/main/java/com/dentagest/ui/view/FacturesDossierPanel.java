package com.dentagest.ui.view;

import com.dentagest.domain.Facture;
import com.dentagest.dto.facture.ConsultationFacturableDto;
import com.dentagest.ui.Theme;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.Scrollable;
import javax.swing.table.DefaultTableModel;

/**
 * Volet « Factures » du dossier médical d'un patient : liste de SES factures, bouton pour facturer
 * une de ses consultations, et en dessous l'écran facture/paiement (cartes, paiement, historique, PDF).
 * Vue seulement : aucun accès à la base, aucune règle métier.
 */
public class FacturesDossierPanel extends JPanel {

    private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final DefaultTableModel modele = new DefaultTableModel(
            new Object[]{"N° facture", "Date", "Montant (MAD)", "Reste à payer (MAD)", "Statut"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = Theme.tableau(modele);
    private final JButton btnFacturer = Theme.bouton("Facturer une consultation", true);
    private final JLabel lblMessage = new JLabel(" ");
    private final JLabel lblSituation = new JLabel(" ");
    private final FacturePaiementPanel detail = new FacturePaiementPanel();

    private List<Facture> factures = new ArrayList<>();
    private Consumer<Long> surSelection;
    private boolean miseAJour;

    public FacturesDossierPanel() {
        setLayout(new BorderLayout(0, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        detail.masquerSaisieManuelle();
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting() || miseAJour || surSelection == null) {
                return;
            }
            int ligne = table.getSelectedRow();
            if (ligne >= 0 && ligne < factures.size()) {
                surSelection.accept(factures.get(ligne).getIdFacture());
            }
        });

        JLabel titre = new JLabel("Factures du patient");
        titre.setFont(titre.getFont().deriveFont(java.awt.Font.BOLD, 15f));
        JPanel haut = new JPanel(new BorderLayout(10, 0));
        haut.setOpaque(false);
        haut.add(titre, BorderLayout.WEST);
        haut.add(lblMessage, BorderLayout.CENTER);
        haut.add(btnFacturer, BorderLayout.EAST);

        // Liste à hauteur fixe (environ 5 lignes), détail facture/paiement dessous : pas de séparateur à régler.
        JScrollPane liste = new JScrollPane(table);
        liste.setPreferredSize(new java.awt.Dimension(600, 120));
        JPanel nord = new JPanel(new BorderLayout(0, 8));
        nord.setOpaque(false);
        lblSituation.setBorder(BorderFactory.createEmptyBorder(2, 0, 2, 0));
        JPanel enTete = new JPanel(new BorderLayout(0, 4));
        enTete.setOpaque(false);
        enTete.add(haut, BorderLayout.NORTH);
        enTete.add(lblSituation, BorderLayout.SOUTH);
        nord.add(enTete, BorderLayout.NORTH);
        nord.add(liste, BorderLayout.CENTER);

        // Le tout dans un panneau défilant : si la fenêtre est petite, on descend avec l'ascenseur
        // (le formulaire de paiement reste complet au lieu d'être écrasé).
        JPanel contenu = new ContenuDefilant(new BorderLayout(0, 8));
        contenu.setOpaque(false);
        contenu.add(nord, BorderLayout.NORTH);
        contenu.add(detail, BorderLayout.CENTER);
        JScrollPane defilant = new JScrollPane(contenu);
        defilant.setBorder(null);
        defilant.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        defilant.getVerticalScrollBar().setUnitIncrement(16);
        defilant.getViewport().setOpaque(false);
        defilant.setOpaque(false);
        add(defilant, BorderLayout.CENTER);
    }

    /** Panneau qui suit la largeur de la fenêtre : défilement vertical seulement, rien n'est coupé à gauche. */
    private static class ContenuDefilant extends JPanel implements Scrollable {
        ContenuDefilant(java.awt.LayoutManager layout) {
            super(layout);
        }

        @Override
        public java.awt.Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(java.awt.Rectangle zone, int orientation, int direction) {
            return 16;
        }

        @Override
        public int getScrollableBlockIncrement(java.awt.Rectangle zone, int orientation, int direction) {
            return orientation == javax.swing.SwingConstants.VERTICAL ? zone.height - 16 : zone.width - 16;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }

    /** Écran facture/paiement intégré (relié à son propre contrôleur). */
    public FacturePaiementPanel getDetail() {
        return detail;
    }

    public void setOnFacturer(Runnable action) {
        btnFacturer.addActionListener(e -> action.run());
    }

    /** Appelé avec l'identifiant de la facture choisie dans la liste. */
    public void setOnSelection(Consumer<Long> action) {
        this.surSelection = action;
    }

    public void afficherFactures(List<Facture> liste, Map<Long, BigDecimal> restes) {
        Long selectionnee = null;
        int ancienne = table.getSelectedRow();
        if (ancienne >= 0 && ancienne < factures.size()) {
            selectionnee = factures.get(ancienne).getIdFacture();
        }
        miseAJour = true; // la reconstruction de la liste ne doit pas rouvrir une facture
        try {
            factures = new ArrayList<>(liste);
            modele.setRowCount(0);
            for (int i = 0; i < factures.size(); i++) {
                Facture f = factures.get(i);
                modele.addRow(new Object[]{f.getNumero(), f.getDateFacture().format(FORMAT_DATE), f.getMontant(),
                        restes.get(f.getIdFacture()), String.valueOf(f.getStatut())});
                if (f.getIdFacture().equals(selectionnee)) {
                    table.setRowSelectionInterval(i, i);
                }
            }
        } finally {
            miseAJour = false;
        }
        afficherSituation(liste, restes);
        if (factures.isEmpty()) {
            message("Aucune facture pour ce patient.", true);
        } else {
            message(" ", true);
        }
    }

    /**
     * Situation financière du patient (RG-08), calculée sur ses factures non annulées :
     * total facturé, déjà payé, reste dû (crédit). Soldée quand le reste dû est nul.
     */
    private void afficherSituation(List<Facture> liste, Map<Long, BigDecimal> restes) {
        BigDecimal total = BigDecimal.ZERO;
        BigDecimal reste = BigDecimal.ZERO;
        for (Facture f : liste) {
            if ("ANNULEE".equals(String.valueOf(f.getStatut()))) {
                continue;
            }
            total = total.add(f.getMontant());
            BigDecimal r = restes.get(f.getIdFacture());
            reste = reste.add(r == null ? BigDecimal.ZERO : r);
        }
        BigDecimal paye = total.subtract(reste);
        String statut = reste.signum() == 0 ? "Soldée" : "En cours";
        lblSituation.setText("Situation financière : total " + total + " MAD  |  payé " + paye
                + " MAD  |  reste dû " + reste + " MAD  |  " + statut);
        lblSituation.setFont(lblSituation.getFont().deriveFont(java.awt.Font.BOLD));
        lblSituation.setForeground(reste.signum() == 0 ? Theme.VERT : Theme.ROUGE);
    }

    /** Boîte « Consultation à facturer ». Retourne l'identifiant choisi, ou null si annulé. */
    public Long choisirConsultation(List<ConsultationFacturableDto> consultations) {
        JComboBox<ConsultationFacturableDto> choix = new JComboBox<>(
                consultations.toArray(new ConsultationFacturableDto[0]));
        choix.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> liste, Object valeur, int index,
                                                          boolean selection, boolean focus) {
                String texte = "";
                if (valeur instanceof ConsultationFacturableDto d) {
                    texte = "Consultation n° " + d.idConsultation() + " du " + d.dateConsultation().format(FORMAT_DATE)
                            + " - " + d.total() + " MAD";
                }
                return super.getListCellRendererComponent(liste, texte, index, selection, focus);
            }
        });
        int reponse = JOptionPane.showConfirmDialog(this, choix, "Consultation à facturer",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (reponse != JOptionPane.OK_OPTION || choix.getSelectedItem() == null) {
            return null;
        }
        return ((ConsultationFacturableDto) choix.getSelectedItem()).idConsultation();
    }

    public void message(String texte, boolean succes) {
        lblMessage.setText(texte);
        lblMessage.setForeground(succes ? new Color(0x555555) : Theme.ROUGE);
    }

    public void setChargement(boolean enCours) {
        btnFacturer.setEnabled(!enCours);
    }
}