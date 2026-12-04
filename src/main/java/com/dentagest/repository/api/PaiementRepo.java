package com.dentagest.repository.api;


import com.dentagest.domain.Paiement;
import java.math.BigDecimal;
import java.util.List;

public interface PaiementRepo extends CrudRepo<Paiement, Long> {
    List<Paiement> findByFacture(Long idFacture);
    List<Paiement> findBySituation(Long idSituation);
    BigDecimal totalPayeFacture(Long idFacture);
    BigDecimal totalPayeSituation(Long idSituation);
    BigDecimal totalEntrees(Long idCaisse);
}
