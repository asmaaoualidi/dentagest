package com.dentagest.ui.antecedent;

import com.dentagest.dto.antecedent.AntecedentDto;
import com.dentagest.ui.contrellers.AntecedentController;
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
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingUtilities;

/**
 * Écran « Antécédents » du médecin : liste de référence (BF-11).
 * Les antécédents d'un patient se gèrent depuis l'écran Patients (bouton « Antécédents »).
 */
public class AntecedentsView extends JPanel {

    private static final long serialVersionUID = 1L;

    private final AntecedentController controller;
    private final AntecedentTableModel modele = new AntecedentTableModel(true);
    private final JTable tableau = new JTable(modele);
    private final JLabel compteur = Theme.sousTitre(" ");
    private final BoutonArrondi boutonModifier = new BoutonArrondi("Modifier", BoutonArrondi.Style.SECONDAIRE);
    private final BoutonArrondi boutonSupprimer = new BoutonArrondi("Supprimer", BoutonArrondi.Style.DANGER);

    public AntecedentsView(AntecedentController controller) {
        super(new BorderLayout(0, 18));
        this.controller = controller;
        setBackground(Theme.FOND);
        setBorder(BorderFactory.createEmptyBorder(26, 30, 26, 30));

        add(creerEnTete(), BorderLayout.NORTH);
        add(creerTableau(), BorderLayout.CENTER);
        charger();
    }

    private JPanel creerEnTete() {
        JPanel entete = new JPanel(new BorderLayout());
        entete.setOpaque(false);
        JPanel titres = new JPanel();
        titres.setLayout(new BoxLayout(titres, BoxLayout.Y_AXIS));
        titres.setOpaque(false);
        titres.add(Theme.titre("Antécédents"));
        titres.add(Theme.sousTitre("Liste de référence : chaque antécédent y est enregistré une seule fois"));
        entete.add(titres, BorderLayout.WEST);

        BoutonArrondi nouveau = new BoutonArrondi("+ Nouvel antécédent", BoutonArrondi.Style.PRINCIPAL);
        nouveau.addActionListener(e -> ouvrirFormulaire(null));
        boutonModifier.addActionListener(e -> ouvrirFormulaire(selection()));
        boutonSupprimer.addActionListener(e -> supprimer());
        JPanel droite = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6));
        droite.setOpaque(false);
        droite.add(boutonModifier);
        droite.add(boutonSupprimer);
        droite.add(nouveau);
        entete.add(droite, BorderLayout.EAST);
        return entete;
    }

    private JPanel creerTableau() {
        Theme.styliserTableau(tableau);
        tableau.getColumnModel().getColumn(0).setPreferredWidth(320);
        tableau.getSelectionModel().addListSelectionListener(e -> actualiserBoutons());
        tableau.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && selection() != null) {
                    ouvrirFormulaire(selection());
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
        Resultat<List<AntecedentDto>> resultat = controller.listerReference();
        if (resultat.succes()) {
            modele.remplir(resultat.valeur());
            compteur.setText(resultat.valeur().size() + " antécédent(s) dans la liste");
        } else {
            Messages.erreur(this, resultat.message());
        }
        actualiserBoutons();
    }

    private AntecedentDto selection() {
        int ligne = tableau.getSelectedRow();
        return ligne < 0 ? null : modele.antecedentA(tableau.convertRowIndexToModel(ligne));
    }

    private void actualiserBoutons() {
        boolean choisi = selection() != null;
        boutonModifier.setEnabled(choisi);
        boutonSupprimer.setEnabled(choisi);
    }

    private void ouvrirFormulaire(AntecedentDto antecedent) {
        AntecedentFormDialog dialogue = new AntecedentFormDialog(SwingUtilities.getWindowAncestor(this),
                controller, antecedent);
        dialogue.setVisible(true);
        if (dialogue.estEnregistre()) {
            charger();
        }
    }

    private void supprimer() {
        AntecedentDto antecedent = selection();
        if (antecedent == null
                || !Messages.confirmer(this, "Supprimer « " + antecedent.nom() + " » de la liste de référence ?")) {
            return;
        }
        Resultat<Void> resultat = controller.supprimer(antecedent);
        if (resultat.succes()) {
            Messages.information(this, resultat.message());
            charger();
        } else {
            Messages.erreur(this, resultat.message());
        }
    }
}
