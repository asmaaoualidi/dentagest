package com.dentagest.service.impl;

import com.dentagest.domain.Act;
import com.dentagest.dto.catalogue.ActDto;
import com.dentagest.dto.catalogue.ActRequest;
import com.dentagest.exceptions.ServiceException;
import com.dentagest.exceptions.ValidationException;
import com.dentagest.repository.api.ActRepo;
import com.dentagest.securite.ControleAcces;
import com.dentagest.securite.Droit;
import com.dentagest.service.api.ActFormValidator;
import com.dentagest.service.api.ActService;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Catalogue des actes (BF-18) avec contrôle des droits (BF-04) : administrateur gère, médecin consulte. */
public class ActServiceImpl implements ActService {

    private final ActRepo actRepo;
    private final ActFormValidator validator;
    private final ControleAcces controleAcces;

    public ActServiceImpl(ActRepo actRepo, ActFormValidator validator, ControleAcces controleAcces) {
        this.actRepo = actRepo;
        this.validator = validator;
        this.controleAcces = controleAcces;
    }

    @Override
    public List<ActDto> lister() {
        controleAcces.verifierConsultation(Droit.CATALOGUE_ACTES);
        List<ActDto> dtos = new ArrayList<>();
        for (Act act : actRepo.findAll()) {
            dtos.add(versDto(act));
        }
        return dtos;
    }

    @Override
    public ActDto trouverParId(Long idAct) {
        controleAcces.verifierConsultation(Droit.CATALOGUE_ACTES);
        return versDto(actExistant(idAct));
    }

    @Override
    public ActDto creer(ActRequest r) {
        controleAcces.verifierGestion(Droit.CATALOGUE_ACTES);
        Map<String, String> erreurs = validator.valider(r);
        verifierNomUnique(erreurs, r == null ? null : r.nom(), null);
        if (!erreurs.isEmpty()) {
            throw new ValidationException(erreurs);
        }
        Act act = new Act();
        act.setNom(r.nom().trim());
        act.setPrixBase(r.prixBase());
        return versDto(actRepo.save(act));
    }

    @Override
    public ActDto modifier(ActRequest r) {
        controleAcces.verifierGestion(Droit.CATALOGUE_ACTES);
        Map<String, String> erreurs = validator.valider(r);
        if (r != null && r.idAct() != null) {
            verifierNomUnique(erreurs, r.nom(), r.idAct());
        }
        if (!erreurs.isEmpty()) {
            throw new ValidationException(erreurs);
        }
        Act act = actExistant(r.idAct());
        act.setNom(r.nom().trim());
        act.setPrixBase(r.prixBase());
        // Les consultations déjà faites gardent leur prix appliqué (CA-16) : seul le catalogue change.
        actRepo.update(act);
        return versDto(act);
    }

    @Override
    public void supprimer(Long idAct) {
        controleAcces.verifierGestion(Droit.CATALOGUE_ACTES);
        actExistant(idAct);
        if (actRepo.estUtilise(idAct)) {
            throw new ServiceException("Cet acte figure dans des consultations : suppression impossible.");
        }
        actRepo.deleteById(idAct);
    }

    private void verifierNomUnique(Map<String, String> erreurs, String nom, Long idExclu) {
        if (!erreurs.containsKey("nom") && !ReglesSaisie.estVide(nom)
                && actRepo.existsByNom(nom.trim(), idExclu)) {
            erreurs.put("nom", "Un acte porte déjà ce nom.");
        }
    }

    private Act actExistant(Long idAct) {
        if (idAct == null) {
            throw new ServiceException("Aucun acte sélectionné.");
        }
        Act act = actRepo.findById(idAct);
        if (act == null) {
            throw new ServiceException("Acte introuvable : " + idAct);
        }
        return act;
    }

    private ActDto versDto(Act a) {
        return new ActDto(a.getIdAct(), a.getNom(), a.getPrixBase());
    }
}