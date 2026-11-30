package com.dentagest.repository.api;

import com.dentagest.domain.Patient;
import java.util.List;

/** Accès à la table patient. */
public interface PatientRepo extends CrudRepo<Patient, Long> {

    /** Recherche par CIN, nom ou prénom (CA-07). */
    List<Patient> rechercher(String motCle);

    /** Vrai si un autre patient a déjà ce CIN (CIN unique). */
    boolean existsByCin(String cin, Long idExclu);
}
