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
import com.dentagest.securite.UtilisateurCourant;
import com.dentagest.service.api.CabinetFormValidator;
import com.dentagest.service.api.CabinetService;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Gestion de plusieurs cabinets (BF-05) et en-tête des documents (BF-06). */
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
    public List<CabinetDto> listerCabinets() {
        controleAcces.verifierGestion(Droit.CABINET);
        List<CabinetDto> cabinets = new ArrayList<>();
        for (Cabinet cabinet : cabinetRepo.findAll()) {
            cabinets.add(versDto(cabinet));
        }
        return cabinets;
    }

    @Override
    public CabinetDto trouverParId(Long idCabinet) {
        controleAcces.verifierGestion(Droit.CABINET);
        return versDto(cabinetExistant(idCabinet));
    }

    @Override
    public CabinetDto creer(CabinetRequest r) {
        controleAcces.verifierGestion(Droit.CABINET);
        valider(r, null);
        Cabinet cabinet = new Cabinet();
        remplir(cabinet, r);
        cabinetRepo.save(cabinet);
        return versDto(cabinet);
    }

    @Override
    public CabinetDto modifier(Long idCabinet, CabinetRequest r) {
        controleAcces.verifierGestion(Droit.CABINET);
        Cabinet cabinet = cabinetExistant(idCabinet);
        valider(r, idCabinet);
        remplir(cabinet, r);
        cabinetRepo.update(cabinet);
        return versDto(cabinet);
    }

    @Override
    public EnTeteDocumentDto getEnTeteDocuments() {
        Long idCabinet = UtilisateurCourant.getIdCabinet();
        if (idCabinet == null) {
            throw new ServiceException("L'utilisateur connecté n'est rattaché à aucun cabinet.");
        }
        return getEnTeteDocuments(idCabinet);
    }

    @Override
    public EnTeteDocumentDto getEnTeteDocuments(Long idCabinet) {
        Cabinet cabinet = cabinetExistant(idCabinet);
        return new EnTeteDocumentDto(cabinet.getNom(), cabinet.getAdresse(), cabinet.getTelephone(),
                cabinet.getEmail(), cabinet.getIce());
    }

    // ------------------------------------------------------------------ règles internes

    /** Champs du formulaire, puis règle qui demande la base : ICE unique. */
    private void valider(CabinetRequest r, Long idExclu) {
        Map<String, String> erreurs = validator.valider(r);
        if (r != null && !erreurs.containsKey("ice")
                && cabinetRepo.existsByIce(ReglesSaisie.sansEspaces(r.ice().trim()), idExclu)) {
            erreurs.put("ice", "Cet ICE est déjà utilisé par un autre cabinet.");
        }
        if (!erreurs.isEmpty()) {
            throw new ValidationException(erreurs);
        }
    }

    private void remplir(Cabinet cabinet, CabinetRequest r) {
        cabinet.setNom(r.nom().trim());
        cabinet.setAdresse(r.adresse().trim());
        cabinet.setTelephone(ReglesSaisie.sansEspaces(r.telephone().trim()));
        cabinet.setEmail(ReglesSaisie.estVide(r.email()) ? null : r.email().trim());
        cabinet.setIce(ReglesSaisie.sansEspaces(r.ice().trim()));
    }

    private Cabinet cabinetExistant(Long idCabinet) {
        if (idCabinet == null) {
            throw new ServiceException("Aucun cabinet sélectionné.");
        }
        Cabinet cabinet = cabinetRepo.findById(idCabinet);
        if (cabinet == null) {
            throw new ServiceException("Cabinet introuvable : " + idCabinet);
        }
        return cabinet;
    }

    private CabinetDto versDto(Cabinet c) {
        return new CabinetDto(c.getIdCabinet(), c.getNom(), c.getAdresse(), c.getTelephone(),
                c.getEmail(), c.getIce());
    }
}
