package com.dentagest.dto.catalogue;

import java.math.BigDecimal;

/** Acte du catalogue renvoyé aux écrans. */
public record ActDto(Long idAct, String nom, BigDecimal prixBase) {
}