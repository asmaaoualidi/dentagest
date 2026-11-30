package com.dentagest.service.api;

import com.dentagest.domain.Depense;
import com.dentagest.domain.ModePaiement;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface DepenseService {
    /** Dépense liée à une charge (RG-10) ; diminue le solde de la caisse (RG-09). */
    Depense enregistrer(String role, Long idCharge, LocalDate date, BigDecimal montant, String description,
                        ModePaiement mode);
    List<Depense> lister(String role);
    List<Depense> listerParCharge(String role, Long idCharge);
}
