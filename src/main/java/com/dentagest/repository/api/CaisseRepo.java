package com.dentagest.repository.api;


import com.dentagest.domain.Caisse;
import com.dentagest.dto.MouvementCaisseDto;
import java.math.BigDecimal;
import java.util.List;

public interface CaisseRepo extends CrudRepo<Caisse, Long> {
    Caisse findOuverte();
    Caisse findOuverteForUpdate();
    void ajouterAuSolde(Long idCaisse, BigDecimal delta);
    List<MouvementCaisseDto> journal(Long idCaisse);
}
