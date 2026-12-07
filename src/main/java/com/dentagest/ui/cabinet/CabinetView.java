package com.dentagest.ui.cabinet;

import com.dentagest.dto.cabinet.CabinetDto;
import com.dentagest.dto.cabinet.EnTeteDocumentDto;
import com.dentagest.ui.contrellers.CabinetController;
import com.dentagest.ui.contrellers.Resultat;
import com.dentagest.ui.theme.BoutonArrondi;
import com.dentagest.ui.theme.LogoDentaGest;
import com.dentagest.ui.theme.Messages;
import com.dentagest.ui.theme.Theme;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingUtilities;

/**
 * Écran « Cabinets » de l'administrateur (BF-05).
 * Remarque du professeur : l'application gère plusieurs cabinets.
 * En haut : la liste des cabinets. En bas : l'aperçu de l'en-tête des documents (BF-06) du cabinet sélectionné.
 */
public class CabinetView extends JPanel {

    private static final long serialVersionUID = 1L;

    private final CabinetController controller;
    private final CabinetTableModel modele = new CabinetTableModel();
    private final JTable tableau = new JTable(modele);
    private final BoutonArrondi boutonModifier = new BoutonArrondi("Modifier", BoutonArrondi.Style.SECONDAIRE);
    private final JPanel apercu = new JPanel();

    public CabinetView(CabinetController controller) {
        super(new BorderLayout(0, 18));
        this.controller = controller;
        setBackground(Theme.FOND);
        setBorder(BorderFactory.createEmptyBorder(26, 30, 26, 30));

        add(creerEnTete(), BorderLayout.NORTH);
        add(creerTableau(), BorderLayout.CENTER);
        add(creerCarteApercu(), BorderLayout.SOUTH);
        charger();
    }

    private JPanel creerEnTete() {
        JPanel entete = new JPanel(new BorderLayout());
        entete.setOpaque(false);

        JPanel titres = new JPanel();
        titres.setLayout(new BoxLayout(titres, BoxLayout.Y_AXIS));
        titres.setOpaque(false);
        titres.add(Theme.titre("Cabinets"));
        titres.add(Theme.sousTitre("Cabinets gérés par l'application ; chaque utilisateur est rattaché à l'un d'eux"));
        entete.add(titres, BorderLayout.WEST);

        BoutonArrondi nouveau = new BoutonArrondi("+ Nouveau cabinet", BoutonArrondi.Style.PRINCIPAL);
        nouveau.addActionListener(e -> ouvrirFormulaire(null));
        boutonModifier.addActionListener(e -> ouvrirFormulaire(cabinetSelectionne()));
        JPanel droite = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6));
        droite.setOpaque(false);
        droite.add(boutonModifier);
        droite.add(nouveau);
        entete.add(droite, BorderLayout.EAST);
        return entete;
    }

    private JPanel creerTableau() {
        Theme.styliserTableau(tableau);
        tableau.getColumnModel().getColumn(1).setPreferredWidth(240); // adresse plus large
        tableau.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                boutonModifier.setEnabled(cabinetSelectionne() != null);
                actualiserApercu();
            }
        });
        tableau.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && cabinetSelectionne() != null) {
                    ouvrirFormulaire(cabinetSelectionne());
                }
            }
        });
        JPanel carte = Theme.carte();
        carte.setLayout(new BorderLayout());
        carte.add(Theme.defilement(tableau), BorderLayout.CENTER);
        return carte;
    }

    private JPanel creerCarteApercu() {
        JPanel carte = Theme.carte();
        carte.setLayout(new BorderLayout(0, 12));
        carte.setPreferredSize(new Dimension(0, 190));
        JLabel titre = new JLabel("Aperçu de l'en-tête des documents du cabinet sélectionné");
        titre.setFont(Theme.police(Font.BOLD, 16));
        titre.setForeground(Theme.TEXTE);
        carte.add(titre, BorderLayout.NORTH);

        // Imitation d'une page PDF : fond blanc, logo, nom en bleu, coordonnées, filet bleu.
        apercu.setLayout(new BorderLayout(14, 0));
        apercu.setBackground(Color.WHITE);
        apercu.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 1, 3, 1, Theme.BLEU),
                BorderFactory.createEmptyBorder(14, 18, 14, 18)));
        carte.add(apercu, BorderLayout.CENTER);
        return carte;
    }

    private void charger() {
        Resultat<List<CabinetDto>> resultat = controller.lister();
        if (resultat.succes()) {
            modele.remplir(resultat.valeur());
            if (modele.getRowCount() > 0) {
                tableau.setRowSelectionInterval(0, 0);
            }
        } else {
            Messages.erreur(this, resultat.message());
        }
        boutonModifier.setEnabled(cabinetSelectionne() != null);
        actualiserApercu();
    }

    private CabinetDto cabinetSelectionne() {
        int ligne = tableau.getSelectedRow();
        return ligne < 0 ? null : modele.cabinetA(tableau.convertRowIndexToModel(ligne));
    }

    private void ouvrirFormulaire(CabinetDto cabinet) {
        CabinetFormDialog dialogue = new CabinetFormDialog(SwingUtilities.getWindowAncestor(this),
                controller, cabinet);
        dialogue.setVisible(true);
        if (dialogue.estEnregistre()) {
            charger();
        }
    }

    /** L'aperçu est construit avec la même méthode que les PDF : getEnTeteDocuments() (BF-06). */
    private void actualiserApercu() {
        apercu.removeAll();
        CabinetDto cabinet = cabinetSelectionne();
        if (cabinet == null) {
            apercu.add(Theme.sousTitre("Sélectionnez un cabinet dans la liste."), BorderLayout.CENTER);
        } else {
            Resultat<EnTeteDocumentDto> resultat = controller.enTeteDocuments(cabinet.idCabinet());
            if (!resultat.succes()) {
                apercu.add(Theme.sousTitre(resultat.message()), BorderLayout.CENTER);
            } else {
                afficherEnTete(resultat.valeur());
            }
        }
        apercu.revalidate();
        apercu.repaint();
    }

    private void afficherEnTete(EnTeteDocumentDto entete) {
        JPanel colonneLogo = new JPanel(new BorderLayout());
        colonneLogo.setOpaque(false);
        colonneLogo.add(new JLabel(LogoDentaGest.icone(52)), BorderLayout.NORTH);
        apercu.add(colonneLogo, BorderLayout.WEST);
        JPanel lignes = new JPanel();
        lignes.setLayout(new BoxLayout(lignes, BoxLayout.Y_AXIS));
        lignes.setOpaque(false);
        JLabel nomCabinet = new JLabel(entete.nom());
        nomCabinet.setFont(Theme.police(Font.BOLD, 18));
        nomCabinet.setForeground(Theme.BLEU);
        lignes.add(nomCabinet);
        for (String ligne : entete.lignes()) {
            JLabel label = new JLabel(ligne);
            label.setFont(Theme.police(Font.PLAIN, 13));
            label.setForeground(Theme.TEXTE);
            lignes.add(label);
        }
        apercu.add(lignes, BorderLayout.CENTER);
    }
}
