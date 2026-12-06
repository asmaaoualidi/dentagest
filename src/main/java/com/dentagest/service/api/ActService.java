package com.dentagest.service.api;

import com.dentagest.dto.catalogue.ActDto;
import com.dentagest.dto.catalogue.ActRequest;
import java.util.List;

/** Catalogue des actes (BF-18). */
public interface ActService {
    List<ActDto> lister();

    ActDto trouverParId(Long idAct);

    ActDto creer(ActRequest requete);

    ActDto modifier(ActRequest requete);

    void supprimer(Long idAct);
}