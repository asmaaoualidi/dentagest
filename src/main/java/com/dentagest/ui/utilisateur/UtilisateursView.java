package com.dentagest.ui.utilisateur;

import com.dentagest.domain.StatutCompte;
import com.dentagest.dto.utilisateur.UserDto;
import com.dentagest.ui.contrellers.Resultat;
import com.dentagest.ui.contrellers.UtilisateurController;
import com.dentagest.ui.theme.BoutonArrondi;
import com.dentagest.ui.theme.Messages;
import com.dentagest.ui.theme.PastilleStatut;
import com.dentagest.ui.theme.Theme;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/**
 * Écran « Utilisateurs » de l'administrateur (BF-02, BF-03).
 * Pas de maquette dans le cahier des charges : il reprend la présentation de l'écran E-02 Patients
 * (titre, recherche, bouton principal, tableau simple) et les pastilles de statut de la charte.
 */
public class UtilisateursView extends JPanel {

    private static final long serialVersionUID = 1L;

    private final UtilisateurController controller;
    private final UtilisateurTableModel modele = new UtilisateurTableModel();
    private final JTable tableau = new JTable(modele);
    private final JTextField recherche = Theme.champ();
    private final BoutonArrondi boutonModifier = new BoutonArrondi("Modifier", BoutonArrondi.Style.SECONDAIRE);
    private final BoutonArrondi boutonStatut = new BoutonArrondi("Désactiver", BoutonArrondi.Style.DANGER);

    public UtilisateursView(UtilisateurController controller) {
        super(new BorderLayout(0, 18));
        this.controller = controller;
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
        titres.add(Theme.titre("Utilisateurs"));
        titres.add(Theme.sousTitre("Comptes, rôle unique et statut de chaque utilisateur du cabinet"));
        entete.add(titres, BorderLayout.WEST);

        BoutonArrondi nouveau = new BoutonArrondi("+ Nouvel utilisateur", BoutonArrondi.Style.PRINCIPAL);
        nouveau.addActionListener(e -> ouvrirFormulaire(null));
        JPanel droite = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 6));
        droite.setOpaque(false);
        droite.add(nouveau);
        entete.add(droite, BorderLayout.EAST);

        // Barre de recherche et actions sur la ligne sélectionnée
        JPanel barre = new JPanel(new BorderLayout(10, 0));
        barre.setOpaque(false);
        barre.setBorder(BorderFactory.createEmptyBorder(16, 0, 0, 0));
        recherche.setToolTipText("Nom, prénom ou login");
        recherche.addActionListener(e -> charger());
        BoutonArrondi chercher = new BoutonArrondi("Rechercher", BoutonArrondi.Style.SECONDAIRE);
        chercher.addActionListener(e -> charger());
        JPanel gauche = new JPanel(new BorderLayout(10, 0));
        gauche.setOpaque(false);
        gauche.add(new JLabel("Nom, prénom ou login :"), BorderLayout.WEST);
        gauche.add(recherche, BorderLayout.CENTER);
        gauche.add(chercher, BorderLayout.EAST);
        barre.add(gauche, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        boutonModifier.addActionListener(e -> ouvrirFormulaire(compteSelectionne()));
        boutonStatut.addActionListener(e -> changerStatut());
        actions.add(boutonModifier);
        actions.add(boutonStatut);
        barre.add(actions, BorderLayout.EAST);

        JPanel tout = new JPanel(new BorderLayout());
        tout.setOpaque(false);
        tout.add(entete, BorderLayout.NORTH);
        tout.add(barre, BorderLayout.SOUTH);
        return tout;
    }

    private JPanel creerTableau() {
        Theme.styliserTableau(tableau);
        tableau.getColumnModel().getColumn(3).setPreferredWidth(220); // colonne Rôle plus large
        tableau.getColumnModel().getColumn(UtilisateurTableModel.COLONNE_STATUT)
                .setCellRenderer(new PastilleStatut(new PastilleStatut.Choix() {
                    @Override
                    public Color couleur(Object valeur) {
                        return valeur == StatutCompte.ACTIF ? Theme.VERT : Theme.GRIS;
                    }

                    @Override
                    public String texte(Object valeur) {
                        return ((StatutCompte) valeur).getLibelle();
                    }
                }));
        tableau.getSelectionModel().addListSelectionListener(e -> actualiserBoutons());
        tableau.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && compteSelectionne() != null) {
                    ouvrirFormulaire(compteSelectionne());
                }
            }
        });

        JPanel carte = Theme.carte();
        carte.setLayout(new BorderLayout());
        carte.add(Theme.defilement(tableau), BorderLayout.CENTER);
        return carte;
    }

    private void charger() {
        Resultat<List<UserDto>> resultat = controller.rechercher(recherche.getText());
        if (resultat.succes()) {
            modele.remplir(resultat.valeur());
        } else {
            Messages.erreur(this, resultat.message());
        }
        actualiserBoutons();
    }

    private UserDto compteSelectionne() {
        int ligne = tableau.getSelectedRow();
        return ligne < 0 ? null : modele.compteA(tableau.convertRowIndexToModel(ligne));
    }

    /** Les boutons Modifier et Désactiver/Activer dépendent de la ligne sélectionnée. */
    private void actualiserBoutons() {
        UserDto compte = compteSelectionne();
        boutonModifier.setEnabled(compte != null);
        boutonStatut.setEnabled(compte != null);
        boolean actif = compte == null || compte.statut() == StatutCompte.ACTIF;
        boutonStatut.setText(actif ? "Désactiver" : "Activer");
    }

    private void ouvrirFormulaire(UserDto compte) {
        UtilisateurFormDialog dialogue = new UtilisateurFormDialog(
                SwingUtilities.getWindowAncestor(this), controller, compte);
        dialogue.setVisible(true);
        if (dialogue.estEnregistre()) {
            charger();
        }
    }

    private void changerStatut() {
        UserDto compte = compteSelectionne();
        if (compte == null) {
            return;
        }
        String question = compte.statut() == StatutCompte.ACTIF
                ? "Désactiver le compte « " + compte.login() + " » ?\nIl ne pourra plus ouvrir de session."
                : "Réactiver le compte « " + compte.login() + " » ?";
        if (!Messages.confirmer(this, question)) {
            return;
        }
        Resultat<UserDto> resultat = controller.changerStatut(compte);
        if (resultat.succes()) {
            Messages.information(this, resultat.message());
            charger();
        } else {
            Messages.erreur(this, resultat.message());
        }
    }
}
