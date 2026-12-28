package com.dentagest.service.api;

import com.dentagest.dto.rendezvous.RendezVousDossierDto;
import java.util.List;

/** Rendez-vous d'un patient pour son dossier médical (BF-10), en lecture seule. */
public interface RendezVousLectureService {

    /** Réservé à qui peut consulter les rendez-vous, et seulement pour un patient de son cabinet. */
    List<RendezVousDossierDto> listerDuPatient(Long idPatient);
}
