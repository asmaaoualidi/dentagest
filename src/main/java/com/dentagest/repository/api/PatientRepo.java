package com.dentagest.repository.api;

import com.dentagest.domain.Patient;
import java.util.List;

/** Accès à la table patient. */
public interface PatientRepo extends CrudRepo<Patient, Long> {

    /** Recherche par CIN, nom ou prénom (CA-07), parmi les patients dont le dossier est géré par ce cabinet. */
    List<Patient> rechercher(String motCle, Long idCabinet);

    /** Nombre de patients du cabinet trouvés par la recherche (pour la pagination). */
    int compter(String motCle, Long idCabinet);

    /** Une page de la recherche dans le cabinet, triée par nom puis prénom : LIMIT taille OFFSET debut. */
    List<Patient> rechercherPage(String motCle, Long idCabinet, int debut, int taille);

    /** Vrai si un autre patient a déjà ce CIN (CIN unique). */
    boolean existsByCin(String cin, Long idExclu);
}
