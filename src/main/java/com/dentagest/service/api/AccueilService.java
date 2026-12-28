package com.dentagest.service.api;

import com.dentagest.dto.AccueilDto;

public interface AccueilService {
    /** Rendez-vous du jour, patients et chiffres financiers pour la page Home. */
    AccueilDto charger(String role);
}
