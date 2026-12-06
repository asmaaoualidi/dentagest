package com.dentagest.service.api;

import com.dentagest.dto.ResumeCaisseDto;

public interface CaisseService {
    /** Solde, entrées (paiements), sorties (dépenses) et journal des mouvements. */
    ResumeCaisseDto consulter(String role);
}
