package com.dentagest.securite;

import static com.dentagest.securite.NiveauAcces.AUCUN;
import static com.dentagest.securite.NiveauAcces.CONSULTER;
import static com.dentagest.securite.NiveauAcces.GERER;

import com.dentagest.domain.TypeRole;

/**
 * Matrice des autorisations (BF-04).
 * Chaque ligne donne le niveau d'accès de l'administrateur, de la secrétaire et du médecin.
 *
 * Mise à jour après les remarques du professeur (06/12/2026) :
 * l'administrateur gère seulement les comptes et les cabinets.
 * - catalogues des actes et des médicaments : le médecin gère, la secrétaire consulte ;
 * - caisse : la secrétaire gère, le médecin consulte ;
 * - charges et dépenses : le médecin gère, la secrétaire consulte.
 *
 * Utilisation par les autres modules, au début d'une méthode de service :
 *   controleAcces.verifierGestion(Droit.FACTURES);
 */
public enum Droit {
    //                          module                 action                                                         admin      secrétaire  médecin
    AUTHENTIFICATION       ("Authentification",     "Se connecter et se déconnecter",                                GERER,     GERER,      GERER),
    COMPTES                ("Comptes",              "Créer, modifier, désactiver un compte et attribuer un rôle",    GERER,     AUCUN,      AUCUN),
    CABINET                ("Cabinets",             "Créer et modifier les cabinets",                                GERER,     AUCUN,      AUCUN),
    CATALOGUE_ACTES        ("Catalogues",           "Gérer les actes et leurs prix de base",                         AUCUN,     CONSULTER,  GERER),
    CATALOGUE_MEDICAMENTS  ("Catalogues",           "Gérer les médicaments",                                         AUCUN,     CONSULTER,  GERER),
    PATIENTS               ("Patients",             "Créer, modifier, rechercher et consulter un patient",           AUCUN,     GERER,      CONSULTER),
    DOSSIER_MEDICAL        ("Dossier médical",      "Consulter le dossier médical",                                  AUCUN,     AUCUN,      GERER),
    ANTECEDENTS            ("Antécédents",          "Gérer la liste de référence et les antécédents d'un patient",   AUCUN,     AUCUN,      GERER),
    RENDEZ_VOUS            ("Rendez-vous",          "Planifier, modifier, annuler un rendez-vous",                   AUCUN,     GERER,      AUCUN),
    AGENDA                 ("Rendez-vous",          "Consulter l'agenda",                                            AUCUN,     GERER,      CONSULTER),
    CONSULTATIONS          ("Consultations",        "Réaliser une consultation et enregistrer les actes",            AUCUN,     AUCUN,      GERER),
    ORDONNANCES            ("Ordonnances",          "Établir une ordonnance et ses prescriptions",                   AUCUN,     AUCUN,      GERER),
    CERTIFICATS            ("Certificats",          "Établir un certificat médical",                                 AUCUN,     AUCUN,      GERER),
    FACTURES               ("Facturation",          "Établir une facture à partir d'une consultation",               AUCUN,     GERER,      AUCUN),
    PAIEMENTS              ("Facturation",          "Enregistrer un paiement",                                       AUCUN,     GERER,      AUCUN),
    SITUATION_FINANCIERE   ("Situation financière", "Consulter la situation financière d'un patient",                AUCUN,     CONSULTER,  AUCUN),
    PDF_ORDONNANCES_CERTIFICATS("Export PDF",       "Imprimer en PDF ordonnances et certificats",                    AUCUN,     AUCUN,      GERER),
    PDF_FACTURES           ("Export PDF",           "Imprimer en PDF les factures",                                  AUCUN,     GERER,      AUCUN),
    CHARGES_DEPENSES       ("Charges et dépenses",  "Gérer les charges et enregistrer les dépenses",                 AUCUN,     CONSULTER,  GERER),
    CAISSE                 ("Caisse",               "Consulter la caisse (solde, entrées, sorties)",                 AUCUN,     GERER,      CONSULTER);

    private final String module;
    private final String action;
    private final NiveauAcces administrateur;
    private final NiveauAcces secretaire;
    private final NiveauAcces medecin;

    Droit(String module, String action,
          NiveauAcces administrateur, NiveauAcces secretaire, NiveauAcces medecin) {
        this.module = module;
        this.action = action;
        this.administrateur = administrateur;
        this.secretaire = secretaire;
        this.medecin = medecin;
    }

    /** Lit la colonne de la matrice qui correspond au rôle donné. */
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
