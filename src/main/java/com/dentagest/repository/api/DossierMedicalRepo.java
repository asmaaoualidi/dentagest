package com.dentagest.repository.api;

import com.dentagest.domain.DossierMedical;

/**
 * Accès à la table dossiermedical, pour les besoins du module 1 :
 * création du dossier avec le patient (BF-08) et lien patient → dossier.
 */
public interface DossierMedicalRepo {

    /** Enregistre un dossier et renseigne son identifiant. */
    DossierMedical save(DossierMedical dossier);

    /** Identifiant du dossier du patient, ou null s'il n'en a pas. */
    Long findIdByPatient(Long idPatient);
}
