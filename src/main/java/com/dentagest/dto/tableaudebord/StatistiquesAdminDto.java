package com.dentagest.dto.tableaudebord;

import java.util.List;

/**
 * Chiffres affichés sur le tableau de bord de l'administrateur.
 *
 * @param comptesActifs     comptes au statut ACTIF
 * @param comptesDesactives comptes au statut DESACTIVE (BF-02)
 * @param medecinsActifs    comptes actifs ayant le rôle médecin
 * @param cabinets          nombre de cabinets gérés par l'application
 * @param parCabinet        le détail, une ligne par cabinet
 *
 * Aucune donnée sur les patients : l'administrateur n'y a pas accès (matrice des autorisations : Patients = N).
 */
public record StatistiquesAdminDto(int comptesActifs, int comptesDesactives, int medecinsActifs,
                                   int cabinets, List<LigneCabinetDto> parCabinet) {
}
