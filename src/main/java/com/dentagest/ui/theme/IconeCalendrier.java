package com.dentagest.ui.theme;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.Icon;

/**
 * Petite icône de calendrier dessinée en Java (pas de fichier image à ajouter au projet) :
 * un cadre arrondi, une bande en haut, deux anneaux et quelques cases.
 */
public class IconeCalendrier implements Icon {

    private static final int TAILLE = 20;

    private final Color couleur;

    public IconeCalendrier(Color couleur) {
        this.couleur = couleur;
    }

    @Override
    public void paintIcon(Component composant, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.translate(x, y);
        g2.setColor(couleur);
        g2.setStroke(new BasicStroke(1.6f));

        g2.drawRoundRect(2, 4, 16, 14, 4, 4);   // le cadre
        g2.fillRect(2, 7, 17, 3);               // la bande du haut
        g2.drawLine(6, 2, 6, 6);                // les deux anneaux
        g2.drawLine(14, 2, 14, 6);
        for (int ligne = 0; ligne < 2; ligne++) {     // les cases des jours
            for (int colonne = 0; colonne < 3; colonne++) {
                g2.fillRect(5 + colonne * 4, 12 + ligne * 3, 2, 2);
            }
        }
        g2.dispose();
    }

    @Override
    public int getIconWidth() {
        return TAILLE;
    }

    @Override
    public int getIconHeight() {
        return TAILLE;
    }
}
