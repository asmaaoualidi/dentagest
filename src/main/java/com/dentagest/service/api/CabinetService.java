package com.dentagest.service.api;

import com.dentagest.dto.cabinet.CabinetDto;
import com.dentagest.dto.cabinet.CabinetRequest;
import com.dentagest.dto.cabinet.EnTeteDocumentDto;
import java.util.List;

/**
 * Cas d'utilisation « Gérer les cabinets » (BF-05, BF-06).
 * Remarque du professeur : plusieurs cabinets peuvent être créés.
 * Les méthodes de gestion sont réservées à l'administrateur (Droit.CABINET).
 */
public interface CabinetService {

    /** Tous les cabinets, triés par nom. */
    List<CabinetDto> listerCabinets();

    CabinetDto trouverParId(Long idCabinet);

    /** Crée un cabinet. L'ICE doit être unique. */
    CabinetDto creer(CabinetRequest request);

    /** Modifie un cabinet existant. */
    CabinetDto modifier(Long idCabinet, CabinetRequest request);

    /**
     * En-tête des PDF (BF-06, CA-06) : cabinet de l'utilisateur connecté.
     * Pas de contrôle de droits : c'est le système qui l'utilise, pour tout document.
     * Utilisé par Asmaa (ordonnances, certificats) et Maryam (factures).
     */
    EnTeteDocumentDto getEnTeteDocuments();

    /** En-tête d'un cabinet précis (aperçu dans l'écran Cabinets). */
    EnTeteDocumentDto getEnTeteDocuments(Long idCabinet);
}
