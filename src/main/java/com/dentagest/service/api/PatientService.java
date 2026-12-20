package com.dentagest.service.api;

import com.dentagest.dto.patient.PatientCreateRequest;
import com.dentagest.dto.patient.PatientDto;
import com.dentagest.dto.patient.PatientPageDto;
import com.dentagest.dto.patient.PatientUpdateRequest;
import java.util.List;

/**
 * Cas d'utilisation « Gérer les patients » (BF-07).
 * Secrétaire : gérer. Médecin : consulter. Administrateur : aucun accès (matrice du cahier des charges).
 */
public interface PatientService {

    List<PatientDto> lister();

    /** Recherche par CIN, nom ou prénom (CA-07). */
    List<PatientDto> rechercher(String motCle);

    /**
     * Une page de la recherche, triée par nom (comme findPage du code du professeur).
     * page commence à 1 ; une page trop grande est ramenée à la dernière.
     */
    PatientPageDto listerPage(int page, int taille, String motCle);

    PatientDto trouverParId(Long idPatient);

    PatientDto creer(PatientCreateRequest request);

    PatientDto modifier(PatientUpdateRequest request);
}
