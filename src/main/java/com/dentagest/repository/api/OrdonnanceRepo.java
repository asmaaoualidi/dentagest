package com.dentagest.repository.api;

import com.dentagest.domain.Ordonnance;
import com.dentagest.domain.Prescription;
import java.util.List;

/**
 * Accès aux tables ordonnance et prescription.
 * save() enregistre seulement l'en-tête : le service ajoute les prescriptions
 * dans la même transaction (JdbcTransactionManager).
 */
public interface OrdonnanceRepo extends CrudRepo<Ordonnance, Long> {

    List<Ordonnance> findByConsultation(Long idConsultation);

    /** Pour le dossier médical complet (BF-10). */
    List<Ordonnance> findByDossier(Long idDossier);

    Prescription ajouterPrescription(Prescription prescription);

    List<Prescription> findPrescriptions(Long idOrdonnance);

    boolean deleteById(Long id);
}
