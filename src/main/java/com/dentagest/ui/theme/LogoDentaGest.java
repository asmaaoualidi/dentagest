package com.dentagest.ui.theme;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.RenderingHints;
import javax.swing.Icon;

/**
 * Logo DentaGest du cahier des charges, dessiné en Java :
 * un cadre bleu (#0A5C80) avec un « D » blanc en italique à gauche,
 * et le nom « DENTAGEST » en capitales bleues sur fond blanc à droite.
 *
 * - LogoDentaGest.complet(largeur) : logo entier (menu, fenêtre Session) ;
 * - LogoDentaGest.icone(taille)    : seulement le carré « D » (icône de fenêtre, en-tête des documents).
 */
public class LogoDentaGest implements Icon {

    /** Bleu du logo, relevé sur l'image du cahier des charges. */
    public static final Color BLEU_LOGO = new Color(0x0A5C80);

    /** Proportions du logo original : 460 × 115. */
    private static final double RAPPORT = 115.0 / 460.0;

    private final int largeur;
    private final int hauteur;
    private final boolean complet;

    private LogoDentaGest(int largeur, int hauteur, boolean complet) {
        this.largeur = largeur;
        this.hauteur = hauteur;
        this.complet = complet;
    }

    public static LogoDentaGest complet(int largeur) {
        return new LogoDentaGest(largeur, (int) Math.round(largeur * RAPPORT), true);
    }

    public static LogoDentaGest icone(int taille) {
        return new LogoDentaGest(taille, taille, false);
    }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // Cadre bleu à coins légèrement arrondis
        int arrondi = Math.max(4, hauteur / 14);
        g2.setColor(BLEU_LOGO);
        g2.fillRoundRect(x, y, largeur, hauteur, arrondi, arrondi);

        // Le « D » blanc en italique, centré dans le carré de gauche
        int carre = hauteur;
        Font policeD = new Font(policeSerif(), Font.BOLD | Font.ITALIC, (int) (hauteur * 0.62));
        g2.setFont(policeD);
        g2.setColor(Color.WHITE);
        FontMetrics mesureD = g2.getFontMetrics();
        int xD = x + (carre - mesureD.stringWidth("D")) / 2;
        int yD = y + (hauteur + mesureD.getAscent() - mesureD.getDescent()) / 2;
        g2.drawString("D", xD, yD);

        if (complet) {
            // Zone blanche à droite, avec une marge bleue tout autour
            int marge = Math.max(2, hauteur / 11);
            int xBlanc = x + carre;
            int largeurBlanc = largeur - carre - marge;
            g2.setColor(Color.WHITE);
            g2.fillRect(xBlanc, y + marge, largeurBlanc, hauteur - 2 * marge);

            // « DENTAGEST » en capitales bleues, lettres espacées
            Font policeNom = new Font(policeSerif(), Font.PLAIN, (int) (hauteur * 0.33));
            g2.setFont(policeNom);
            g2.setColor(BLEU_LOGO);
            FontMetrics mesure = g2.getFontMetrics();
            String nom = "DENTAGEST";
            int espacement = Math.max(1, hauteur / 40);
            int largeurTexte = mesure.stringWidth(nom) + espacement * (nom.length() - 1);
            int xTexte = xBlanc + (largeurBlanc - largeurTexte) / 2;
            int yTexte = y + (hauteur + mesure.getAscent() - mesure.getDescent()) / 2;
            for (char lettre : nom.toCharArray()) {
                g2.drawString(String.valueOf(lettre), xTexte, yTexte);
                xTexte += mesure.charWidth(lettre) + espacement;
            }
        }
        g2.dispose();
    }

    @Override
    public int getIconWidth() {
        return largeur;
    }

    @Override
    public int getIconHeight() {
        return hauteur;
    }

    /** Police avec empattements (comme le logo) : Georgia si elle existe, sinon la police Serif de Java. */
    private static String policeSerif() {
        for (String famille : GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()) {
            if (famille.equalsIgnoreCase("Georgia")) {
                return famille;
            }
        }
        return Font.SERIF;
    }
}
