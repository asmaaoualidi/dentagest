package com.dentagest.service.api;

import com.dentagest.dto.consultation.ActeRealiseRequest;
import com.dentagest.dto.consultation.ConsultationCreateRequest;
import com.dentagest.dto.consultation.ConsultationUpdateRequest;
import java.util.Map;

/** Vérifie la saisie d'une consultation et de ses actes. Renvoie les erreurs par champ. */
public interface ConsultationFormValidator {
    Map<String, String> valider(ConsultationCreateRequest requete);

    Map<String, String> valider(ConsultationUpdateRequest requete);

    Map<String, String> valider(ActeRealiseRequest requete);
}