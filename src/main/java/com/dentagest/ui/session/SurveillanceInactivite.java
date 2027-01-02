package com.dentagest.ui.session;

import java.awt.AWTEvent;
import java.awt.Toolkit;
import java.awt.event.AWTEventListener;
import javax.swing.Timer;

/**
 * BNF-01 : déconnexion automatique après une période d'inactivité.
 *
 * Fonctionnement :
 *   - un minuteur Swing (javax.swing.Timer) compte le temps sans activité ;
 *   - chaque mouvement de souris, clic ou touche du clavier, dans n'importe quelle fenêtre de l'application,
 *     remet le minuteur à zéro (restart) ;
 *   - si le minuteur arrive au bout, l'action « quandInactif » est lancée une seule fois (fermer la session).
 *
 * Le minuteur Swing s'exécute dans le thread de l'interface (EDT) : l'action peut donc fermer des fenêtres.
 */
public class SurveillanceInactivite {

    /** Délai par défaut : 15 minutes sans activité. */
    public static final int MINUTES_PAR_DEFAUT = 15;

    /**
     * Pour une démonstration, le délai peut être raccourci au lancement :
     * option de la machine virtuelle -Ddentagest.inactivite.secondes=30
     */
    private static final String PROPRIETE_SECONDES = "dentagest.inactivite.secondes";

    private static final long EVENEMENTS_SURVEILLES = AWTEvent.KEY_EVENT_MASK | AWTEvent.MOUSE_EVENT_MASK
            | AWTEvent.MOUSE_MOTION_EVENT_MASK | AWTEvent.MOUSE_WHEEL_EVENT_MASK;

    private final Timer minuteur;
    private final AWTEventListener ecouteur;
    private final int delaiMillisecondes;

    public SurveillanceInactivite(Runnable quandInactif) {
        this.delaiMillisecondes = delaiConfigure();
        this.minuteur = new Timer(delaiMillisecondes, e -> {
            arreter();
            quandInactif.run();
        });
        this.minuteur.setRepeats(false); // une seule fois
        this.ecouteur = evenement -> minuteur.restart(); // activité : on recommence à compter
    }

    public void demarrer() {
        Toolkit.getDefaultToolkit().addAWTEventListener(ecouteur, EVENEMENTS_SURVEILLES);
        minuteur.start();
    }

    /** Arrêt : à la déconnexion (bouton ou inactivité), pour ne pas surveiller une session fermée. */
    public void arreter() {
        minuteur.stop();
        Toolkit.getDefaultToolkit().removeAWTEventListener(ecouteur);
    }

    /** Délai lisible pour le message affiché (« 15 minutes », « 30 secondes »). */
    public String delaiEnTexte() {
        int secondes = delaiMillisecondes / 1000;
        if (secondes % 60 == 0) {
            int minutes = secondes / 60;
            return minutes + (minutes > 1 ? " minutes" : " minute");
        }
        return secondes + " secondes";
    }

    private static int delaiConfigure() {
        String valeur = System.getProperty(PROPRIETE_SECONDES);
        if (valeur != null) {
            try {
                int secondes = Integer.parseInt(valeur.trim());
                if (secondes > 0) {
                    return secondes * 1000;
                }
            } catch (NumberFormatException e) {
                System.err.println("Valeur ignorée pour " + PROPRIETE_SECONDES + " : " + valeur);
            }
        }
        return com.dentagest.config.Parametres.minutesInactivite() * 60 * 1000;    }
}
