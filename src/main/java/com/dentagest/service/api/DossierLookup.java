package com.dentagest.service.api;

/**
 * Lien patient -> dossier médical. PROVISOIRE : la table dossiermedical et son service
 * appartiennent à Mohamed. Quand il les publie, ApplicationContext branche sa vraie méthode ici.
 */
@FunctionalInterface
public interface DossierLookup {
    /** Renvoie l'identifiant du dossier médical du patient, ou null s'il n'en a pas. */
    Long idDossierDuPatient(Long idPatient);
}
