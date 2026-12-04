package com.dentagest.service.impl;

import com.dentagest.domain.Cabinet;
import com.dentagest.dto.cabinet.CabinetDto;
import com.dentagest.dto.cabinet.CabinetRequest;
import com.dentagest.dto.cabinet.EnTeteDocumentDto;
import com.dentagest.exceptions.ServiceException;
import com.dentagest.exceptions.ValidationException;
import com.dentagest.repository.api.CabinetRepo;
import com.dentagest.securite.ControleAcces;
import com.dentagest.securite.Droit;
import com.dentagest.service.api.CabinetFormValidator;
import com.dentagest.service.api.CabinetService;
import java.util.Map;

/** Informations du cabinet unique (BF-05) et en-tête des documents (BF-06). */
public class CabinetServiceImpl implements CabinetService {

    private final CabinetRepo cabinetRepo;
    private final CabinetFormValidator validator;
    private final ControleAcces controleAcces;

    public CabinetServiceImpl(CabinetRepo cabinetRepo, CabinetFormValidator validator,
                              ControleAcces controleAcces) {
        this.cabinetRepo = cabinetRepo;
        this.validator = validator;
        this.controleAcces = controleAcces;
    }

    @Override
    public CabinetDto getCabinet() {
        controleAcces.verifierGestion(Droit.CABINET);
        Cabinet cabinet = cabinetRepo.findUnique();
        return cabinet == null ? null : versDto(cabinet);
    }

    @Override
    public CabinetDto enregistrer(CabinetRequest r) {
        controleAcces.verifierGestion(Droit.CABINET);
        Map<String, String> erreurs = validator.valider(r);
        if (!erreurs.isEmpty()) {
            throw new ValidationException(erreurs);
        }

        Cabinet cabinet = cabinetRepo.findUnique();
        boolean nouveau = cabinet == null;
        if (nouveau) {
            cabinet = new Cabinet();
        }
        cabinet.setNom(r.nom().trim());
        cabinet.setAdresse(r.adresse().trim());
        cabinet.setTelephone(ReglesSaisie.sansEspaces(r.telephone().trim()));
        cabinet.setEmail(ReglesSaisie.estVide(r.email()) ? null : r.email().trim());
        cabinet.setIce(ReglesSaisie.sansEspaces(r.ice().trim()));

        // CA-05 : un seul cabinet. On modifie celui qui existe au lieu d'en créer un second.
        if (nouveau) {
            cabinetRepo.save(cabinet);
        } else {
            cabinetRepo.update(cabinet);
        }
        return versDto(cabinet);
    }

    @Override
    public EnTeteDocumentDto getEnTeteDocuments() {
        Cabinet cabinet = cabinetRepo.findUnique();
        if (cabinet == null) {
            throw new ServiceException("Les informations du cabinet ne sont pas encore enregistrées.");
        }
        return new EnTeteDocumentDto(cabinet.getNom(), cabinet.getAdresse(), cabinet.getTelephone(),
                cabinet.getEmail(), cabinet.getIce());
    }

    private CabinetDto versDto(Cabinet c) {
        return new CabinetDto(c.getIdCabinet(), c.getNom(), c.getAdresse(), c.getTelephone(),
                c.getEmail(), c.getIce());
    }
}
