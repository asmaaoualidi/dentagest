package com.dentagest.service.api;

import com.dentagest.dto.ordonnance.OrdonnanceCreateRequest;
import com.dentagest.dto.ordonnance.OrdonnanceDto;
import java.util.List;

/** Ordonnances et prescriptions (BF-19, BF-20). Le médecin gère. */
public interface OrdonnanceService {
    OrdonnanceDto creer(OrdonnanceCreateRequest requete);

    List<OrdonnanceDto> listerParConsultation(Long idConsultation);
}
