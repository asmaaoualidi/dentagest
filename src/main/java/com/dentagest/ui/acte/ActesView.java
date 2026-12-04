package com.dentagest.ui.acte;

import com.dentagest.dto.catalogue.ActDto;
import com.dentagest.securite.ControleAcces;
import com.dentagest.securite.Droit;
import com.dentagest.ui.contrellers.ActController;
import com.dentagest.ui.contrellers.Resultat;
import com.dentagest.ui.theme.BoutonArrondi;
import com.dentagest.ui.theme.Messages;
import com.dentagest.ui.theme.Theme;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingUtilities;

/**
 * Écran « Actes » : catalogue des actes et de leurs prix de base (BF-18).
 * Administrateur : Nouveau, Modifier, Supprimer. Médecin : consultation seule.
 */
public class ActesView extends JPanel {

    private static final long serialVersionUID = 1L;

    private final ActController controller;
    private final boolean peutGerer;
    private final ActeTableModel modele = new ActeTableModel();
    private final JTable tableau = new JTable(modele);
    private final JLabel compteur = Theme.sousTitre(" ");
    private final BoutonArrondi boutonModifier = new BoutonArrondi("Modifier", BoutonArrondi.Style.SECONDAIRE);
    private final BoutonArrondi boutonSupprimer = new BoutonArrondi("Supprimer", BoutonArrondi.Style.SECONDAIRE);

    public ActesView(ActController controller, ControleAcces controleAcces) {
        super(new BorderLayout(0, 18));
        this.controller = controller;
        this.peutGerer = controleAcces.peutGerer(Droit.CATALOGUE_ACTES);
        setBackground(Theme.FOND);
        setBorder(BorderFactory.createEmptyBorder(26, 30, 26, 30));

        add(creerEnTete(), BorderLayout.NORTH);
        add(creerTableau(), BorderLayout.CENTER);
        actualiserBoutons();
        charger();
    }

    private JPanel creerEnTete() {
        JPanel entete = new JPanel(new BorderLayout());
        entete.setOpaque(false);
        JPanel titres = new JPanel();
        titres.setLayout(new BoxLayout(titres, BoxLayout.Y_AXIS));
        titres.setOpaque(false);
        titres.add(Theme.titre("Actes"));
        titres.add(Theme.sousTitre(peutGerer
                ? "Catalogue des actes et de leurs prix de base"
                : "Catalogue des actes (lecture seule pour votre rôle)"));
        entete.add(titres, BorderLayout.WEST);

        if (peutGerer) {
            BoutonArrondi nouveau = new BoutonArrondi("+ Nouvel acte", BoutonArrondi.Style.PRINCIPAL);
            nouveau.addActionListener(e -> ouvrir(null, ActeFormDialog.Mode.CREATION));
            JPanel droite = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 6));
            droite.setOpaque(false);
            droite.add(nouveau);
            entete.add(droite, BorderLayout.EAST);
        }

        JPanel tout = new JPanel(new BorderLayout());
        tout.setOpaque(false);
        tout.add(entete, BorderLayout.NORTH);

        if (peutGerer) {
            JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
            actions.setOpaque(false);
            actions.setBorder(BorderFactory.createEmptyBorder(16, 0, 0, 0));
            boutonModifier.addActionListener(e -> ouvrir(acteSelectionne(), ActeFormDialog.Mode.MODIFICATION));
            boutonSupprimer.addActionListener(e -> supprimer());
            actions.add(boutonModifier);
            actions.add(boutonSupprimer);
            tout.add(actions, BorderLayout.SOUTH);
        }
        return tout;
    }

    private JPanel creerTableau() {
        Theme.styliserTableau(tableau);
        tableau.getSelectionModel().addListSelectionListener(e -> actualiserBoutons());
        tableau.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (peutGerer && e.getClickCount() == 2 && acteSelectionne() != null) {
                    ouvrir(acteSelectionne(), ActeFormDialog.Mode.MODIFICATION);
                }
            }
        });
        JPanel carte = Theme.carte();
        carte.setLayout(new BorderLayout(0, 10));
        carte.add(Theme.defilement(tableau), BorderLayout.CENTER);
        carte.add(compteur, BorderLayout.SOUTH);
        return carte;
    }

    private void charger() {
        Resultat<List<ActDto>> resultat = controller.lister();
        if (resultat.succes()) {
            modele.remplir(resultat.valeur());
            compteur.setText(resultat.valeur().size() + " acte(s)");
        } else {
            Messages.erreur(this, resultat.message());
        }
        actualiserBoutons();
    }

    private ActDto acteSelectionne() {
        int ligne = tableau.getSelectedRow();
        return ligne < 0 ? null : modele.acteA(tableau.convertRowIndexToModel(ligne));
    }

    private void actualiserBoutons() {
        boolean selection = acteSelectionne() != null;
        boutonModifier.setEnabled(selection);
        boutonSupprimer.setEnabled(selection);
    }

    private void ouvrir(ActDto acte, ActeFormDialog.Mode mode) {
        if (mode != ActeFormDialog.Mode.CREATION && acte == null) {
            return;
        }
        ActeFormDialog dialogue = new ActeFormDialog(SwingUtilities.getWindowAncestor(this), controller, acte, mode);
        dialogue.setVisible(true);
        if (dialogue.estEnregistre()) {
            charger();
        }
    }

    private void supprimer() {
        ActDto acte = acteSelectionne();
        if (acte == null) {
            return;
        }
        int choix = JOptionPane.showConfirmDialog(this,
                "Supprimer l'acte « " + acte.nom() + " » ?", "Confirmation",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (choix != JOptionPane.YES_OPTION) {
            return;
        }
        Resultat<Void> resultat = controller.supprimer(acte.idAct());
        if (resultat.succes()) {
            charger();
        } else {
            // Par exemple : « Cet acte figure dans des consultations : suppression impossible. »
            Messages.erreur(this, resultat.message());
        }
    }
}