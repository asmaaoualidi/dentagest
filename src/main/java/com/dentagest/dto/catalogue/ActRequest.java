package com.dentagest.dto.catalogue;

import java.math.BigDecimal;

/** Création (idAct = null) ou modification d'un acte du catalogue (BF-18). */
public record ActRequest(Long idAct, String nom, BigDecimal prixBase) {
}