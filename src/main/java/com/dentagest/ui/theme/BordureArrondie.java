package com.dentagest.ui.theme;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import javax.swing.border.AbstractBorder;

/** Bordure fine à coins arrondis (cartes et champs de saisie). */
public class BordureArrondie extends AbstractBorder {

    private static final long serialVersionUID = 1L;

    private final Color couleur;
    private final int arrondi;

    public BordureArrondie(Color couleur, int arrondi) {
        this.couleur = couleur;
        this.arrondi = arrondi;
    }

    @Override
    public void paintBorder(Component c, Graphics g, int x, int y, int largeur, int hauteur) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(couleur);
        g2.setStroke(new BasicStroke(1.2f));
        g2.drawRoundRect(x, y, largeur - 1, hauteur - 1, arrondi, arrondi);
        g2.dispose();
    }

    @Override
    public Insets getBorderInsets(Component c) {
        return new Insets(2, 2, 2, 2);
    }
}
