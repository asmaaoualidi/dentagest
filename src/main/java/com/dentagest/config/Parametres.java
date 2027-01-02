package com.dentagest.config;

import java.util.prefs.Preferences;

/** Paramètres de l'application, gardés sur ce poste. */
public final class Parametres {

    private static final Preferences PREFS = Preferences.userRoot().node("dentagest");

    private Parametres() {
    }

    public static int minutesInactivite() {
        return Math.max(1, Math.min(60, PREFS.getInt("inactivite", 15)));
    }

    public static void enregistrer(int minutes) {
        PREFS.putInt("inactivite", minutes);
    }
}