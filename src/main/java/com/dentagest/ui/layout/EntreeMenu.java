package com.dentagest.ui.layout;

import com.dentagest.securite.Droit;

/**
 * Une entrée du menu latéral.
 * Elle est affichée seulement si le rôle courant a au moins le niveau demandé sur le droit (BF-04).
 *
 * @param page          identifiant de la page dans la fenêtre principale
 * @param libelle       texte du menu
 * @param droit         ligne de la matrice des autorisations
 * @param gestionExigee vrai : il faut le niveau G ; faux : le niveau C suffit
 * @param responsable   membre de l'équipe qui développe la page
 */
public record EntreeMenu(String page, String libelle, Droit droit, boolean gestionExigee, String responsable) {
}
