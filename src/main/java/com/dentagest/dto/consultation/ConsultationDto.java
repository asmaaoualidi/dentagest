package com.dentagest.dto.consultation;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Consultation renvoyée aux écrans, avec ses actes et son total (BF-15 à BF-17). */
public record ConsultationDto(Long idConsultation, Long idDossier, Long idMedecin,
                              LocalDate dateConsultation, String diagnostic, String remarque,
                              BigDecimal total, List<ConsultationActeDto> actes) {
}