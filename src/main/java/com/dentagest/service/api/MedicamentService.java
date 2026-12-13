package com.dentagest.service.api;

import com.dentagest.dto.catalogue.MedicamentDto;
import com.dentagest.dto.catalogue.MedicamentRequest;
import java.util.List;

/** Catalogue des médicaments (BF-21). Administrateur : gérer. Médecin : consulter. */
public interface MedicamentService {
    List<MedicamentDto> lister();

    MedicamentDto creer(MedicamentRequest requete);

    MedicamentDto modifier(MedicamentRequest requete);

    /** Refusée si le médicament figure dans une prescription (RG-12). */
    void supprimer(Long idMedicament);
}
