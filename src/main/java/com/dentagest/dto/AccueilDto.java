package com.dentagest.dto;

import java.math.BigDecimal;
import java.util.List;

/** Chiffres et données de graphiques affichés sur la page Home de la secrétaire. */
public record AccueilDto(List<RendezVousJourDto> rendezVous, long nombrePatients, String dernierPatient,
                         BigDecimal soldeCaisse, BigDecimal encaisseAujourdhui, BigDecimal resteAEncaisser,
                         long facturesNonSoldees, List<PointGraphiqueDto> encaissementsSemaine,
                         List<PointGraphiqueDto> facturesParStatut, List<PointGraphiqueDto> rendezVousSemaine) {
}
