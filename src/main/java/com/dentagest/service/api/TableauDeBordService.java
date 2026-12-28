package com.dentagest.service.api;

import com.dentagest.dto.tableaudebord.StatistiquesAdminDto;

/** Tableau de bord de l'administrateur : vue d'ensemble des comptes et des cabinets
 * (aucune donnée patient : l'administrateur n'y a pas accès). */
public interface TableauDeBordService {

    /** Réservé à l'administrateur (droit Comptes, niveau Gérer). */
    StatistiquesAdminDto statistiquesAdministrateur();
}
