package com.dentagest.service.api;

import com.dentagest.dto.certificat.CertificatDto;
import com.dentagest.dto.ordonnance.OrdonnanceDto;
import java.util.List;

/**
 * Lecture seule pour le dossier médical complet (BF-10, Mohamed).
 * Les consultations d'un dossier viennent de ConsultationService.listerParDossier.
 * Réservé au rôle qui a le droit de consulter ordonnances et certificats (médecin).
 */
public interface SoinsLectureService {
    List<OrdonnanceDto> listerOrdonnancesParDossier(Long idDossier);

    List<CertificatDto> listerCertificatsParDossier(Long idDossier);
}
