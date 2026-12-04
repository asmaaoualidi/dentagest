package com.dentagest.repository.api;

import com.dentagest.domain.Charge;
import java.util.List;

public interface ChargeRepo extends CrudRepo<Charge, Long> {
    List<Charge> findByCabinet(Long idCabinet);
}