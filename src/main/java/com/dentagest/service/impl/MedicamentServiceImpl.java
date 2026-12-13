package com.dentagest.service.impl;

import com.dentagest.domain.Medicament;
import com.dentagest.dto.catalogue.MedicamentDto;
import com.dentagest.dto.catalogue.MedicamentRequest;
import com.dentagest.exceptions.ServiceException;
import com.dentagest.exceptions.ValidationException;
import com.dentagest.repository.api.MedicamentRepo;
import com.dentagest.securite.ControleAcces;
import com.dentagest.securite.Droit;
import com.dentagest.service.api.MedicamentFormValidator;
import com.dentagest.service.api.MedicamentService;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Catalogue des médicaments (BF-21) : administrateur gère, médecin consulte (BF-04). */
public class MedicamentServiceImpl implements MedicamentService {

    private final MedicamentRepo medicamentRepo;
    private final MedicamentFormValidator validator;
    private final ControleAcces controleAcces;

    public MedicamentServiceImpl(MedicamentRepo medicamentRepo, MedicamentFormValidator validator,
                                 ControleAcces controleAcces) {
        this.medicamentRepo = medicamentRepo;
        this.validator = validator;
        this.controleAcces = controleAcces;
    }

    @Override
    public List<MedicamentDto> lister() {
        controleAcces.verifierConsultation(Droit.CATALOGUE_MEDICAMENTS);
        List<MedicamentDto> dtos = new ArrayList<>();
        for (Medicament m : medicamentRepo.findAll()) {
            dtos.add(versDto(m));
        }
        return dtos;
    }

    @Override
    public MedicamentDto creer(MedicamentRequest r) {
        controleAcces.verifierGestion(Droit.CATALOGUE_MEDICAMENTS);
        Map<String, String> erreurs = validator.valider(r);
        verifierNomUnique(erreurs, r == null ? null : r.nom(), null);
        if (!erreurs.isEmpty()) {
            throw new ValidationException(erreurs);
        }
        Medicament m = new Medicament();
        remplir(m, r);
        return versDto(medicamentRepo.save(m));
    }

    @Override
    public MedicamentDto modifier(MedicamentRequest r) {
        controleAcces.verifierGestion(Droit.CATALOGUE_MEDICAMENTS);
        Map<String, String> erreurs = validator.valider(r);
        if (r != null && r.idMedicament() != null) {
            verifierNomUnique(erreurs, r.nom(), r.idMedicament());
        }
        if (!erreurs.isEmpty()) {
            throw new ValidationException(erreurs);
        }
        Medicament m = medicamentExistant(r.idMedicament());
        remplir(m, r);
        medicamentRepo.update(m);
        return versDto(m);
    }

    /** RG-12 : un médicament utilisé dans une prescription ne se supprime pas. */
    @Override
    public void supprimer(Long idMedicament) {
        controleAcces.verifierGestion(Droit.CATALOGUE_MEDICAMENTS);
        medicamentExistant(idMedicament);
        if (medicamentRepo.estUtilise(idMedicament)) {
            throw new ServiceException("Ce médicament figure dans des prescriptions : suppression impossible.");
        }
        medicamentRepo.deleteById(idMedicament);
    }

    private void verifierNomUnique(Map<String, String> erreurs, String nom, Long idExclu) {
        if (!erreurs.containsKey("nom") && !ReglesSaisie.estVide(nom)
                && medicamentRepo.existsByNom(nom.trim(), idExclu)) {
            erreurs.put("nom", "Un médicament porte déjà ce nom.");
        }
    }

    private Medicament medicamentExistant(Long idMedicament) {
        if (idMedicament == null) {
            throw new ServiceException("Aucun médicament sélectionné.");
        }
        Medicament m = medicamentRepo.findById(idMedicament);
        if (m == null) {
            throw new ServiceException("Médicament introuvable : " + idMedicament);
        }
        return m;
    }

    private void remplir(Medicament m, MedicamentRequest r) {
        m.setNom(r.nom().trim());
        m.setForme(ReglesSaisie.estVide(r.forme()) ? null : r.forme().trim());
        m.setDosage(ReglesSaisie.estVide(r.dosage()) ? null : r.dosage().trim());
    }

    private MedicamentDto versDto(Medicament m) {
        return new MedicamentDto(m.getIdMedicament(), m.getNom(), m.getForme(), m.getDosage());
    }
}
