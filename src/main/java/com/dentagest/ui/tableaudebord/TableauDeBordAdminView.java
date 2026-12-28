package com.dentagest.ui.tableaudebord;

import com.dentagest.dto.tableaudebord.StatistiquesAdminDto;
import com.dentagest.ui.controller.Resultat;
import com.dentagest.ui.controller.TableauDeBordController;
import com.dentagest.ui.theme.BoutonArrondi;
import com.dentagest.ui.theme.Messages;
import com.dentagest.ui.theme.Theme;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.concurrent.ExecutionException;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingWorker;

/**
 * Page « Home » de l'administrateur (son tableau de bord).
 * En haut : quatre chiffres clés (une carte chacun). En bas : le détail par cabinet.
 * Aucun chiffre sur les patients : l'administrateur n'a pas accès aux patients (matrice des autorisations).
 * Les chiffres sont lus dans un SwingWorker (autre thread) pour que la fenêtre ne se fige pas.
 */
public class TableauDeBordAdminView extends JPanel {

    private static final long serialVersionUID = 1L;

    private final TableauDeBordController controller;
    private final LigneCabinetTableModel modele = new LigneCabinetTableModel();
    private final JLabel comptesActifs = chiffre();
    private final JLabel comptesDesactives = chiffre();
    private final JLabel medecinsActifs = chiffre();
    private final JLabel cabinets = chiffre();
    private final JLabel etat = Theme.sousTitre(" ");
    private SwingWorker<Resultat<StatistiquesAdminDto>, Void> chargement;

    public TableauDeBordAdminView(TableauDeBordController controller) {
        super(new BorderLayout(0, 18));
        this.controller = controller;
        setBackground(Theme.FOND);
        setBorder(BorderFactory.createEmptyBorder(26, 30, 26, 30));

        add(creerEnTete(), BorderLayout.NORTH);
        JPanel centre = new JPanel(new BorderLayout(0, 18));
        centre.setOpaque(false);
        centre.add(creerCartes(), BorderLayout.NORTH);
        centre.add(creerTableau(), BorderLayout.CENTER);
        add(centre, BorderLayout.CENTER);
    }

    private JPanel creerEnTete() {
        JPanel entete = new JPanel(new BorderLayout());
        entete.setOpaque(false);
        JPanel titres = new JPanel();
        titres.setLayout(new BoxLayout(titres, BoxLayout.Y_AXIS));
        titres.setOpaque(false);
        titres.add(Theme.titre("Home"));
        titres.add(Theme.sousTitre("Vue d'ensemble des comptes et des cabinets"));
        titres.add(etat);
        entete.add(titres, BorderLayout.WEST);

        BoutonArrondi rafraichir = new BoutonArrondi("Rafraîchir", BoutonArrondi.Style.SECONDAIRE);
        rafraichir.addActionListener(e -> charger());
        JPanel droite = new JPanel();
        droite.setOpaque(false);
        droite.add(rafraichir);
        entete.add(droite, BorderLayout.EAST);
        return entete;
    }

    private JPanel creerCartes() {
        JPanel ligne = new JPanel(new GridLayout(1, 4, 16, 0));
        ligne.setOpaque(false);
        ligne.add(carte(comptesActifs, "Comptes actifs", Theme.VERT));
        ligne.add(carte(comptesDesactives, "Comptes désactivés", Theme.GRIS));
        ligne.add(carte(medecinsActifs, "Médecins actifs", Theme.BLEU));
        ligne.add(carte(cabinets, "Cabinets", Theme.BLEU));
        return ligne;
    }

    private JPanel creerTableau() {
        JTable tableau = new JTable(modele);
        Theme.styliserTableau(tableau);
        tableau.getColumnModel().getColumn(0).setPreferredWidth(340); // nom du cabinet en entier
        JPanel carte = Theme.carte();
        carte.setLayout(new BorderLayout(0, 10));
        JLabel titre = new JLabel("Par cabinet");
        titre.setFont(Theme.police(Font.BOLD, 16));
        titre.setForeground(Theme.TEXTE);
        carte.add(titre, BorderLayout.NORTH);
        carte.add(Theme.defilement(tableau), BorderLayout.CENTER);
        return carte;
    }

    /** Une carte : un grand nombre coloré au-dessus de son libellé. */
    private static JPanel carte(JLabel nombre, String libelle, Color couleur) {
        JPanel carte = Theme.carte();
        carte.setLayout(new BoxLayout(carte, BoxLayout.Y_AXIS));
        nombre.setForeground(couleur);
        JLabel texte = new JLabel(libelle);
        texte.setFont(Theme.police(Font.PLAIN, 14));
        texte.setForeground(Theme.TEXTE_SECONDAIRE);
        carte.add(nombre);
        carte.add(texte);
        return carte;
    }

    private static JLabel chiffre() {
        JLabel label = new JLabel("—");
        label.setFont(Theme.police(Font.BOLD, 30));
        return label;
    }

    /**
     * Relit les chiffres. Appelée à chaque ouverture de la page et par le bouton « Rafraîchir ».
     * Un chargement encore en cours est annulé : seul le dernier résultat est affiché.
     */
    public void charger() {
        if (chargement != null) {
            chargement.cancel(false);
        }
        etat.setText("Chargement…");
        SwingWorker<Resultat<StatistiquesAdminDto>, Void> travail = new SwingWorker<>() {
            @Override
            protected Resultat<StatistiquesAdminDto> doInBackground() {
                return controller.statistiquesAdministrateur(); // autre thread : lecture de la base
            }

            @Override
            protected void done() {
                if (isCancelled() || chargement != this) {
                    return; // une demande plus récente a été lancée
                }
                try {
                    afficher(get());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    etat.setText(" ");
                    Messages.erreur(TableauDeBordAdminView.this, "Impossible de charger le tableau de bord.");
                }
            }
        };
        chargement = travail;
        travail.execute();
    }

    /** Dans l'EDT : remplit les cartes et le tableau. */
    private void afficher(Resultat<StatistiquesAdminDto> resultat) {
        if (!resultat.succes()) {
            etat.setText(" ");
            Messages.erreur(this, resultat.message());
            return;
        }
        StatistiquesAdminDto s = resultat.valeur();
        comptesActifs.setText(String.valueOf(s.comptesActifs()));
        comptesDesactives.setText(String.valueOf(s.comptesDesactives()));
        medecinsActifs.setText(String.valueOf(s.medecinsActifs()));
        cabinets.setText(String.valueOf(s.cabinets()));
        modele.remplir(s.parCabinet());
        etat.setText(" ");
    }
}
