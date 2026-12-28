package com.dentagest.dto;

import java.math.BigDecimal;

/** Un point d'un graphique : une clé (pour la couleur), un libellé affiché et une valeur. */
public record PointGraphiqueDto(String cle, String libelle, BigDecimal valeur) {
}
