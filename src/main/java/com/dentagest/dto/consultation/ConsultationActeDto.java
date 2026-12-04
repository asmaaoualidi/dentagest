package com.dentagest.dto.consultation;

import java.math.BigDecimal;

/** Acte réalisé pendant une consultation, avec le prix appliqué à ce moment-là. */
public record ConsultationActeDto(Long idConsultationActe, Long idAct, String nomAct,
                                  String numeroDent, BigDecimal prixApplique) {
}