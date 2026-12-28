package com.dentagest.dto.rendezvous;

import java.time.LocalDateTime;

/**
 * Un rendez-vous affiché dans le volet « Rendez-vous » du dossier médical (BF-10), en lecture seule.
 *
 * @param idRendezVous identifiant du rendez-vous
 * @param dateHeure    date et heure
 * @param motif        motif (peut être vide)
 * @param statut       statut enregistré par l'écran Agenda (PLANIFIE, ANNULE…)
 * @param nomMedecin   « Dr Nom Prénom »
 */
public record RendezVousDossierDto(Long idRendezVous, LocalDateTime dateHeure, String motif, String statut,
                                   String nomMedecin) {
}
