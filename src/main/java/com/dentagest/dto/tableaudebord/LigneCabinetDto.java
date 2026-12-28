package com.dentagest.dto.tableaudebord;

/**
 * Une ligne du tableau « Par cabinet » du tableau de bord de l'administrateur.
 *
 * @param nomCabinet    nom du cabinet
 * @param comptesActifs comptes actifs rattachés au cabinet (tous rôles)
 * @param medecins      comptes médecins actifs du cabinet
 * @param secretaires   comptes secrétaires actifs du cabinet
 *
 * Pas de nombre de patients : l'administrateur n'a aucun accès aux patients (matrice des autorisations).
 */
public record LigneCabinetDto(String nomCabinet, int comptesActifs, int medecins, int secretaires) {
}
