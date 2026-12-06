package com.dentagest.dto.consultation;

import java.time.LocalDate;

/** Modification d'une consultation (BF-15). */
public record ConsultationUpdateRequest(Long idConsultation, LocalDate dateConsultation,
                                        String diagnostic, String remarque) {
}