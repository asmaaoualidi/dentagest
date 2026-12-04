package com.dentagest.service.api;

import com.dentagest.dto.SituationDetailDto;

public interface SituationFinanciereService {
    /** Factures, paiements et crédit restant d'un patient (via son dossier). */
    SituationDetailDto consulter(String role, Long idDossier);
    /** Recalcule total, payé et crédit (RG-08). Appelée par les autres services. */
    void recalculer(Long idSituation);
}