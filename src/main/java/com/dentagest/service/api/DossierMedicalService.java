package com.dentagest.service.api;

import com.dentagest.dto.dossier.DossierMedicalDto;
import com.dentagest.dto.dossier.MedecinChoixDto;
import java.util.List;

/**
 * Dossier médical du patient (BF-08 à BF-10), dans le module 1 depuis la remarque du professeur :
 * le dossier va avec le patient.
 * Secrétaire : partie administrative (n° du dossier, médecin traitant). Médecin : tout le dossier.
 */
public interface DossierMedicalService {

    /** Dossier du patient ; les observations ne sont renvoyées qu'au médecin (BNF-02). */
    DossierMedicalDto trouverParPatient(Long idPatient);

    /** Médecins actifs, pour choisir le médecin traitant (CA-09). */
    List<MedecinChoixDto> listerMedecins();

    /** BF-09 / CA-09 : un seul médecin traitant, choisi parmi les comptes médecin actifs (null = aucun). */
    DossierMedicalDto choisirMedecinTraitant(Long idPatient, Long idMedecin);

    /** Observations médicales, réservées au médecin. */
    DossierMedicalDto modifierObservations(Long idPatient, String observations);
}
