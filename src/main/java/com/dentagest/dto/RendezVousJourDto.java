package com.dentagest.dto;

/** Une ligne de la liste « Rendez-vous d'aujourd'hui » de la page Home. */
public record RendezVousJourDto(String heure, String patient, String medecin, String motif, String statut) {
}
