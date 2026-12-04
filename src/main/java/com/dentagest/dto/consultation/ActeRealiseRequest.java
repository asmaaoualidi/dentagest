package com.dentagest.dto.consultation;

import java.math.BigDecimal;

/**
 * Ajout d'un acte à une consultation (BF-16).
 * numeroDent est facultatif. Si prixApplique est null, le prix de base du catalogue est utilisé.
 */
public record ActeRealiseRequest(Long idConsultation, Long idAct, String numeroDent, BigDecimal prixApplique) {
}