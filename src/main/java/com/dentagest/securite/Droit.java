
package com.dentagest.securite;

import static com.dentagest.securite.NiveauAcces.AUCUN;
import static com.dentagest.securite.NiveauAcces.CONSULTER;
import static com.dentagest.securite.NiveauAcces.GERER;

import com.dentagest.domain.TypeRole;

/**
 * Matrice des autorisations (BF-04).
 * Chaque ligne donne le niveau d'accès de l'administrateur,
 * de la secrétaire et du médecin.
 */
public enum Droit {

    // Module                         Action                                      Admin       Secrétaire  Médecin
    AUTHENTIFICATION("Authentification", "Se connecter et se déconnecter",       GERER,      GERER,      GERER),
    COMPTES("Comptes", "Créer, modifier, désactiver un compte et attribuer un rôle", GERER, AUCUN, AUCUN),
    CABINET("Cabinets", "Créer et modifier les cabinets",                         GERER,      AUCUN,      AUCUN),
    ACCUEIL("Accueil", "Voir la page Home (rendez-vous du jour, chiffres, accès rapides)", AUCUN, CONSULTER, AUCUN),

    CATALOGUE_ACTES("Catalogues", "Gérer les actes et leurs prix de base",        AUCUN,      CONSULTER,  GERER),
    CATALOGUE_MEDICAMENTS("Catalogues", "Gérer les médicaments",                  AUCUN,      CONSULTER,  GERER),

    PATIENTS("Patients", "Créer, modifier, rechercher et consulter un patient",   AUCUN,      GERER,      GERER),
    DOSSIER_MEDICAL("Dossier médical", "Consulter le dossier médical",            AUCUN,      CONSULTER,  GERER),
    ANTECEDENTS("Antécédents", "Gérer la liste de référence et les antécédents d'un patient", AUCUN, AUCUN, GERER),

    // Partie Mohamed : rendez-vous et agenda
    RENDEZ_VOUS("Rendez-vous", "Planifier, modifier, annuler un rendez-vous",     AUCUN,      GERER,      GERER),
    AGENDA("Rendez-vous", "Consulter et gérer l'agenda",                           AUCUN,      GERER,      GERER),

    CONSULTATIONS("Consultations", "Réaliser une consultation et enregistrer les actes", AUCUN, AUCUN, GERER),
    ORDONNANCES("Ordonnances", "Établir une ordonnance et ses prescriptions",     AUCUN,      AUCUN,      GERER),
    CERTIFICATS("Certificats", "Établir un certificat médical",                   AUCUN,      AUCUN,      GERER),

    FACTURES("Facturation", "Établir une facture à partir d'une consultation",    AUCUN,      GERER,      GERER),
    PAIEMENTS("Facturation", "Enregistrer un paiement",                           AUCUN,      GERER,      GERER),
    SITUATION_FINANCIERE("Situation financière", "Consulter la situation financière d'un patient", AUCUN, CONSULTER, AUCUN),

    PDF_ORDONNANCES_CERTIFICATS("Export PDF", "Imprimer en PDF ordonnances et certificats", AUCUN, AUCUN, GERER),
    PDF_FACTURES("Export PDF", "Imprimer en PDF les factures",                    AUCUN,      GERER,      GERER),

    CHARGES_DEPENSES("Charges et dépenses", "Gérer les charges et enregistrer les dépenses", AUCUN, CONSULTER, GERER),
    CAISSE("Caisse", "Consulter la caisse (solde, entrées, sorties)",              AUCUN,      GERER,      CONSULTER);

    private final String module;
    private final String action;
    private final NiveauAcces administrateur;
    private final NiveauAcces secretaire;
    private final NiveauAcces medecin;

    Droit(String module, String action,
          NiveauAcces administrateur,
          NiveauAcces secretaire,
          NiveauAcces medecin) {

        this.module = module;
        this.action = action;
        this.administrateur = administrateur;
        this.secretaire = secretaire;
        this.medecin = medecin;
    }

    /**
     * Lit la colonne de la matrice qui correspond au rôle donné.
     */
    public NiveauAcces niveauPour(TypeRole role) {
        if (role == null) {
            return AUCUN;
        }

        switch (role) {
            case ADMINISTRATEUR:
                return administrateur;
            case SECRETAIRE:
                return secretaire;
            case MEDECIN:
                return medecin;
            default:
                return AUCUN;
        }
    }

    public String getModule() {
        return module;
    }

    public String getAction() {
        return action;
    }
}
