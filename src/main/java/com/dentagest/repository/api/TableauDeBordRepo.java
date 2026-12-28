package com.dentagest.repository.api;

import com.dentagest.dto.tableaudebord.LigneCabinetDto;
import java.util.List;

/** Comptages pour le tableau de bord de l'administrateur (lecture seule). */
public interface TableauDeBordRepo {

    /** Nombre de comptes ayant ce statut (ACTIF ou DESACTIVE). */
    int compterComptes(String statut);

    /** Nombre de comptes actifs ayant ce rôle (ADMINISTRATEUR, MEDECIN ou SECRETAIRE). */
    int compterComptesActifs(String role);

    int compterCabinets();

    /** Une ligne par cabinet, triée par nom. */
    List<LigneCabinetDto> statistiquesParCabinet();
}
