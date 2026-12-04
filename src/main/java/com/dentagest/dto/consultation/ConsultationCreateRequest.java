package com.dentagest.dto.consultation;

import java.time.LocalDate;

/** Création d'une consultation (BF-15). */
public record ConsultationCreateRequest(Long idDossier, Long idMedecin, LocalDate dateConsultation,
                                        String diagnostic, String remarque) {
}