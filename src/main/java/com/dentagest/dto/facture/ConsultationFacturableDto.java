package com.dentagest.dto.facture;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Consultation d'un dossier qui peut encore être facturée (pas de facture, au moins un acte).
 * Ne contient aucune donnée médicale (pas de diagnostic) : la secrétaire peut la voir.
 */
public record ConsultationFacturableDto(Long idConsultation, LocalDate dateConsultation, BigDecimal total) {
}
