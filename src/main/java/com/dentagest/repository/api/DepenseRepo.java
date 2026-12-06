package com.dentagest.repository.api;


import com.dentagest.domain.Depense;
import java.math.BigDecimal;
import java.util.List;

public interface DepenseRepo extends CrudRepo<Depense, Long> {
    List<Depense> findByCharge(Long idCharge);
    BigDecimal totalSorties(Long idCaisse);
}
