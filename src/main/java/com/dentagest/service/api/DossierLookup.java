package com.dentagest.service.api;

/**
 * Lien patient -> dossier médical.
 * Branché dans ApplicationContext sur DossierMedicalRepo.findIdByPatient (table dossiermedical, BF-08).
 */
@FunctionalInterface
public interface DossierLookup {
    /** Renvoie l'identifiant du dossier médical du patient, ou null s'il n'en a pas. */
    Long idDossierDuPatient(Long idPatient);
}
