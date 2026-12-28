package com.dentagest.ui.theme;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * Panneau de formulaire en deux colonnes.
 * Chaque champ a un libellé au-dessus et une zone d'erreur rouge en dessous (« erreurs par champ »).
 * La clé du champ est la même que celle utilisée par les validateurs (ex. "login", "cin").
 */
public class Formulaire extends JPanel {

    private static final long serialVersionUID = 1L;

    private final Map<String, JComponent> champs = new LinkedHashMap<>();
    private final Map<String, JLabel> erreurs = new LinkedHashMap<>();
    private final Map<String, JComponent> blocs = new LinkedHashMap<>();
    private int position = 0;

    public Formulaire() {
        super(new GridBagLayout());
        setOpaque(false);
    }

    /** Ajoute un champ sur une colonne (2 champs par ligne). */
    public void ajouter(String cle, String libelle, boolean obligatoire, JComponent champ) {
        placer(cle, libelle, obligatoire, champ, 1);
    }

    /** Ajoute un champ qui prend toute la largeur. */
    public void ajouterLarge(String cle, String libelle, boolean obligatoire, JComponent champ) {
        if (position % 2 == 1) {
            position++; // commence sur une nouvelle ligne
        }
        placer(cle, libelle, obligatoire, champ, 2);
        position++;
    }

    private void placer(String cle, String libelle, boolean obligatoire, JComponent champ, int largeur) {
        JPanel bloc = new JPanel(new GridBagLayout());
        bloc.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        c.gridy = 0;
        c.insets = new Insets(0, 0, 5, 0);
        bloc.add(Theme.libelle(libelle, obligatoire), c);
        c.gridy = 1;
        c.insets = new Insets(0, 0, 2, 0);
        bloc.add(champ, c);
        JLabel erreur = Theme.erreur();
        c.gridy = 2;
        bloc.add(erreur, c);

        GridBagConstraints p = new GridBagConstraints();
        p.gridx = position % 2;
        p.gridy = position / 2;
        p.gridwidth = largeur;
        p.fill = GridBagConstraints.HORIZONTAL;
        p.weightx = 1;
        p.insets = new Insets(4, p.gridx == 0 ? 0 : 10, 4, p.gridx == 0 && largeur == 1 ? 10 : 0);
        add(bloc, p);
        position++;

        champs.put(cle, champ);
        erreurs.put(cle, erreur);
        blocs.put(cle, bloc);
    }

    /** Affiche les erreurs renvoyées par le service ; efface celles des champs devenus corrects. */
    public void afficherErreurs(Map<String, String> messages) {
        for (String cle : erreurs.keySet()) {
            String message = messages.get(cle);
            erreurs.get(cle).setText(message == null ? " " : message);
            JComponent champ = champs.get(cle);
            if (champ instanceof JTextField) {
                ((JTextField) champ).setBorder(Theme.bordureChamp(message != null));
            } else if (champ instanceof ChampDate) {
                ((ChampDate) champ).champTexte().setBorder(Theme.bordureChamp(message != null));
            }
        }
    }

    public void effacerErreurs() {
        afficherErreurs(Map.of());
    }

    /** Affiche ou cache un champ (ex. spécialité visible seulement pour un médecin). */
    public void afficherChamp(String cle, boolean visible) {
        JComponent bloc = blocs.get(cle);
        if (bloc != null) {
            bloc.setVisible(visible);
        }
    }
}
