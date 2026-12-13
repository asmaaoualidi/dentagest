package com.dentagest.pdf;

import com.dentagest.ui.theme.LogoDentaGest;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import javax.imageio.ImageIO;

/**
 * Logo DentaGest en image PNG, pour l'en-tête des documents PDF (BF-06).
 * Le logo est dessiné par LogoDentaGest (le même que dans le menu) : aucun fichier image à ajouter au projet.
 */
public final class LogoPdf {

    /** Largeur de dessin : grande, pour que le logo reste net une fois réduit dans le PDF. */
    private static final int LARGEUR = 1380;

    private static byte[] png;

    private LogoPdf() {
    }

    /** Octets du fichier PNG du logo complet (calculés une seule fois). */
    public static synchronized byte[] png() {
        if (png == null) {
            LogoDentaGest logo = LogoDentaGest.complet(LARGEUR);
            BufferedImage image = new BufferedImage(logo.getIconWidth(), logo.getIconHeight(),
                    BufferedImage.TYPE_INT_ARGB);
            logo.paintIcon(null, image.getGraphics(), 0, 0);
            try (ByteArrayOutputStream sortie = new ByteArrayOutputStream()) {
                ImageIO.write(image, "png", sortie);
                png = sortie.toByteArray();
            } catch (Exception e) {
                throw new IllegalStateException("Logo PDF impossible : " + e.getMessage(), e);
            }
        }
        return png;
    }
}
