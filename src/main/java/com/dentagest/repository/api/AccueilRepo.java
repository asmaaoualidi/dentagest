package com.dentagest.repository.api;

import com.dentagest.dto.PointGraphiqueDto;
import com.dentagest.dto.RendezVousJourDto;
import java.math.BigDecimal;
import java.util.List;

/** Lectures seules pour la page Home (aucune écriture). */
public interface AccueilRepo {
    /** Rendez-vous non annulés d'aujourd'hui, par heure. */
    List<RendezVousJourDto> rendezVousDuJour();
    long nombrePatients();
    /** « Prénom Nom » du dernier patient ajouté, ou chaîne vide. */
    String dernierPatient();
    /** Solde de la caisse ouverte. */
    BigDecimal soldeCaisse();
    /** Total des paiements enregistrés aujourd'hui. */
    BigDecimal encaisseAujourdhui();
    /** Total restant à payer sur les factures non annulées (RG-08). */
    BigDecimal resteAEncaisser();
    /** Factures non payées ou partiellement payées. */
    long nombreFacturesNonSoldees();
    /** Paiements des 7 derniers jours, un point par jour (0 quand il n'y en a pas). */
    List<PointGraphiqueDto> encaissementsSemaine();
    /** Nombre de factures non annulées par statut (graphique en anneau). */
    List<PointGraphiqueDto> facturesParStatut();
    /** Rendez-vous non annulés des 7 prochains jours, un point par jour. */
    List<PointGraphiqueDto> rendezVousSemaine();
}
