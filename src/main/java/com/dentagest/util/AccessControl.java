
package com.dentagest.util;

import com.dentagest.exceptions.FinanceException;
import java.text.Normalizer;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public final class AccessControl {

    public static final String ADMINISTRATEUR = "ADMINISTRATEUR";
    public static final String SECRETAIRE = "SECRETAIRE";
    public static final String MEDECIN = "MEDECIN";

    private static final Map<Action, Set<String>> DROITS =
            new EnumMap<>(Action.class);

    static {
        // Facturation : secrétaire et médecin
        DROITS.put(Action.FACTURER, Set.of(SECRETAIRE, MEDECIN));

        // Paiements : secrétaire et médecin
        DROITS.put(Action.ENREGISTRER_PAIEMENT, Set.of(SECRETAIRE, MEDECIN));

        // Situation financière : secrétaire et médecin
        DROITS.put(Action.CONSULTER_SITUATION, Set.of(SECRETAIRE, MEDECIN));

        // Export PDF : secrétaire et médecin
        DROITS.put(Action.EXPORTER_FACTURE_PDF, Set.of(SECRETAIRE, MEDECIN));

        // Charges et dépenses : médecin
        DROITS.put(Action.GERER_CHARGES, Set.of(MEDECIN));
        DROITS.put(Action.ENREGISTRER_DEPENSE, Set.of(MEDECIN));

        // Caisse : secrétaire et médecin
        DROITS.put(Action.CONSULTER_CAISSE, Set.of(SECRETAIRE, MEDECIN));
    }

    private AccessControl() {
    }

    public static boolean autorise(String role, Action action) {
        if (role == null || action == null) {
            return false;
        }

        Set<String> rolesAutorises = DROITS.get(action);

        return rolesAutorises != null
                && rolesAutorises.contains(normaliser(role));
    }

    public static void exiger(String role, Action action) {
        if (!autorise(role, action)) {
            throw new FinanceException(
                    "Action non autorisée pour votre rôle."
            );
        }
    }

    private static String normaliser(String role) {
        return Normalizer.normalize(role, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .trim()
                .toUpperCase(Locale.ROOT);
    }
}
