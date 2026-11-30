package com.dentagest.ui.layout;

import com.dentagest.ui.theme.Theme;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Page provisoire pour les écrans des autres modules.
 * Le menu est déjà filtré par rôle : il suffira de remplacer cette page par l'écran réel.
 */
public class PageEnConstruction extends JPanel {

    private static final long serialVersionUID = 1L;

    public PageEnConstruction(EntreeMenu entree) {
        super(new BorderLayout());
        setBackground(Theme.FOND);
        setBorder(BorderFactory.createEmptyBorder(26, 30, 26, 30));

        JPanel entete = new JPanel();
        entete.setLayout(new BoxLayout(entete, BoxLayout.Y_AXIS));
        entete.setOpaque(false);
        entete.add(Theme.titre(entree.libelle()));
        entete.add(Theme.sousTitre("Module de " + entree.responsable()));
        add(entete, BorderLayout.NORTH);

        JPanel carte = Theme.carte();
        carte.setLayout(new GridBagLayout());
        JLabel texte = new JLabel("<html><center>Cet écran sera intégré par " + entree.responsable()
                + ".<br>Votre rôle y a accès : « " + entree.droit().getAction() + " ».</center></html>");
        texte.setFont(Theme.police(Font.PLAIN, 15));
        texte.setForeground(Theme.TEXTE_SECONDAIRE);
        carte.add(texte);
        JPanel marge = new JPanel(new BorderLayout());
        marge.setOpaque(false);
        marge.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));
        marge.add(carte, BorderLayout.CENTER);
        add(marge, BorderLayout.CENTER);
    }
}
