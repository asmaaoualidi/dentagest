package com.dentagest.repository.api;

import com.dentagest.dto.rendezvous.RendezVousDossierDto;
import java.util.List;

/**
 * Lecture seule des rendez-vous d'un patient, pour le volet « Rendez-vous » du dossier (BF-10).
 * La planification, la modification et l'annulation restent dans l'écran Agenda (module de Mohamed).
 */
public interface RendezVousLectureRepo {

    /** Les rendez-vous du patient, du plus récent au plus ancien. */
    List<RendezVousDossierDto> findByPatient(Long idPatient);
}
