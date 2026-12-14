package com.dentagest.repository.api;

import com.dentagest.domain.Antecedent;
import java.util.List;

/**
 * Accès à la table de jointure patient_antecedent (relation plusieurs-à-plusieurs).
 * Une ligne = « ce patient a cet antécédent ».
 */
public interface PatientAntecedentRepo {

    /** Antécédents d'un patient, triés par catégorie puis par nom. */
    List<Antecedent> findAntecedentsDuPatient(Long idPatient);

    /** Vrai si le patient a déjà cet antécédent. */
    boolean existe(Long idPatient, Long idAntecedent);

    void ajouter(Long idPatient, Long idAntecedent);

    /** Retourne vrai si une ligne a été supprimée. */
    boolean retirer(Long idPatient, Long idAntecedent);

    /** Nombre de patients qui ont cet antécédent. */
    int compterPatients(Long idAntecedent);
}
