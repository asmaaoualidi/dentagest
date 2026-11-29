package com.dentagest.service.api;

import com.dentagest.dto.patient.PatientCreateRequest;
import com.dentagest.dto.patient.PatientDto;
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

    PatientDto trouverParId(Long idPatient);

    PatientDto creer(PatientCreateRequest request);

    PatientDto modifier(PatientUpdateRequest request);
}
