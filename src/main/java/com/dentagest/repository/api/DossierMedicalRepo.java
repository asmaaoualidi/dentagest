package com.dentagest.repository.api;

import com.dentagest.domain.DossierMedical;
import java.util.List;
import java.util.Map;

/**
 * Accès à la table dossiermedical (module 1) : création avec le patient (BF-08),
 * lien patient → dossier, médecin traitant (BF-09) et observations du médecin.
 */
public interface DossierMedicalRepo {

    /** Enregistre un dossier et renseigne son identifiant. */
    DossierMedical save(DossierMedical dossier);

    /** Identifiant du dossier du patient, ou null s'il n'en a pas. */
    Long findIdByPatient(Long idPatient);

    /** Dossier complet du patient, ou null s'il n'en a pas. */
    DossierMedical findByPatient(Long idPatient);

    /** BF-09 : enregistre le médecin traitant (null = aucun). */
    void updateMedecinTraitant(Long idDossier, Long idMedecin);

    /** Observations médicales du dossier (réservées au médecin). */
    void updateObservations(Long idDossier, String observations);

    /**
     * Nom du médecin traitant de chaque patient de la liste (« Dr Nom Prénom »), en une seule requête.
     * Un patient sans médecin traitant n'apparaît pas dans le résultat.
     */
    Map<Long, String> nomsMedecinsTraitants(List<Long> idsPatients);
}
