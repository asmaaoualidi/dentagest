package com.dentagest.service.api;

import com.dentagest.domain.Charge;
import java.math.BigDecimal;
import java.util.List;

public interface ChargeService {
    Charge creer(String role, String nom, String type, BigDecimal montantPrevu, String periodicite,
                 Long idCabinet);
    Charge modifier(String role, Charge charge);
    List<Charge> lister(String role, Long idCabinet);
}
