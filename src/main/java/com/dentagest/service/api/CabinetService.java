package com.dentagest.service.api;

import com.dentagest.dto.cabinet.CabinetDto;
import com.dentagest.dto.cabinet.CabinetRequest;
import com.dentagest.dto.cabinet.EnTeteDocumentDto;

/** Cas d'utilisation « Gérer les informations du cabinet » (BF-05, BF-06). */
public interface CabinetService {

    /** Le cabinet unique, ou null s'il n'est pas encore enregistré. Réservé à l'administrateur. */
    CabinetDto getCabinet();

    /** Crée le cabinet s'il n'existe pas, sinon le modifie : il n'y a jamais deux cabinets (CA-05). */
    CabinetDto enregistrer(CabinetRequest request);

    /**
     * En-tête des PDF (BF-06, CA-06) pour Asmaa et Maryam.
     * Pas de contrôle de droits : c'est le système qui l'utilise, pour tout document.
     */
    EnTeteDocumentDto getEnTeteDocuments();
}
