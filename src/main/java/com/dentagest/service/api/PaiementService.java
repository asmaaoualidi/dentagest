package com.dentagest.service.api;

import com.dentagest.domain.ModePaiement;
import com.dentagest.domain.Paiement;
import java.math.BigDecimal;
import java.util.List;

public interface PaiementService {
    /** Paiement total ou partiel ; met à jour facture, situation financière et caisse. */
    Paiement enregistrer(String role, Long idFacture, BigDecimal montant, ModePaiement mode);
    List<Paiement> historique(String role, Long idFacture);
    BigDecimal resteAPayer(String role, Long idFacture);
}
