package com.dentagest.repository.api;

import com.dentagest.domain.Certificat;
import java.util.List;

/** Accès à la table certificat. */
public interface CertificatRepo extends CrudRepo<Certificat, Long> {

    List<Certificat> findByConsultation(Long idConsultation);

    /** Pour le dossier médical complet (BF-10). */
    List<Certificat> findByDossier(Long idDossier);

    boolean deleteById(Long id);
}