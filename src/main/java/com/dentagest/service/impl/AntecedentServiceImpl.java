package com.dentagest.service.impl;

import com.dentagest.domain.Antecedent;
import com.dentagest.dto.antecedent.AntecedentDto;
import com.dentagest.dto.antecedent.AntecedentRequest;
import com.dentagest.exceptions.ServiceException;
import com.dentagest.exceptions.ValidationException;
import com.dentagest.repository.api.AntecedentRepo;
import com.dentagest.repository.api.PatientAntecedentRepo;
import com.dentagest.repository.api.PatientRepo;
import com.dentagest.securite.ControleAcces;
import com.dentagest.securite.Droit;
import com.dentagest.service.api.AntecedentFormValidator;
import com.dentagest.service.api.AntecedentService;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Liste de référence des antécédents et antécédents de chaque patient (BF-11, CA-11). */
public class AntecedentServiceImpl implements AntecedentService {

    private final AntecedentRepo antecedentRepo;
    private final PatientAntecedentRepo patientAntecedentRepo;
    private final PatientRepo patientRepo;
    private final AntecedentFormValidator validator;
    private final ControleAcces controleAcces;

    public AntecedentServiceImpl(AntecedentRepo antecedentRepo, PatientAntecedentRepo patientAntecedentRepo,
                                 PatientRepo patientRepo, AntecedentFormValidator validator,
                                 ControleAcces controleAcces) {
        this.antecedentRepo = antecedentRepo;
        this.patientAntecedentRepo = patientAntecedentRepo;
        this.patientRepo = patientRepo;
        this.validator = validator;
        this.controleAcces = controleAcces;
    }

    // ------------------------------------------------------------------ liste de référence

    @Override
    public List<AntecedentDto> listerReference() {
        controleAcces.verifierConsultation(Droit.ANTECEDENTS);
        List<AntecedentDto> dtos = new ArrayList<>();
        for (Antecedent a : antecedentRepo.findAll()) {
            dtos.add(versDto(a, patientAntecedentRepo.compterPatients(a.getIdAntecedent())));
        }
        return dtos;
    }

    @Override
    public AntecedentDto creer(AntecedentRequest r) {
        controleAcces.verifierGestion(Droit.ANTECEDENTS);
        valider(r, null);
        Antecedent antecedent = new Antecedent(null, r.nom().trim(), r.categorie());
        antecedentRepo.save(antecedent);
        return versDto(antecedent, 0);
    }

    @Override
    public AntecedentDto modifier(Long idAntecedent, AntecedentRequest r) {
        controleAcces.verifierGestion(Droit.ANTECEDENTS);
        Antecedent antecedent = antecedentExistant(idAntecedent);
        valider(r, idAntecedent);
        antecedent.setNom(r.nom().trim());
        antecedent.setCategorie(r.categorie());
        antecedentRepo.update(antecedent);
        return versDto(antecedent, patientAntecedentRepo.compterPatients(idAntecedent));
    }

    @Override
    public void supprimer(Long idAntecedent) {
        controleAcces.verifierGestion(Droit.ANTECEDENTS);
        Antecedent antecedent = antecedentExistant(idAntecedent);
        int patients = patientAntecedentRepo.compterPatients(idAntecedent);
        if (patients > 0) {
            // Comme pour les catalogues (RG-12) : on ne supprime pas une donnée encore utilisée.
            throw new ServiceException("« " + antecedent.getNom() + " » est l'antécédent de " + patients
                    + " patient(s) : retirez-le d'abord de leurs fiches.");
        }
        antecedentRepo.deleteById(idAntecedent);
    }

    // ------------------------------------------------------------------ antécédents d'un patient

    @Override
    public List<AntecedentDto> listerDuPatient(Long idPatient) {
        controleAcces.verifierConsultation(Droit.ANTECEDENTS);
        patientExistant(idPatient);
        List<AntecedentDto> dtos = new ArrayList<>();
        for (Antecedent a : patientAntecedentRepo.findAntecedentsDuPatient(idPatient)) {
            dtos.add(versDto(a, 0));
        }
        return dtos;
    }

    @Override
    public void ajouterAuPatient(Long idPatient, Long idAntecedent) {
        controleAcces.verifierGestion(Droit.ANTECEDENTS);
        patientExistant(idPatient);
        Antecedent antecedent = antecedentExistant(idAntecedent);
        if (patientAntecedentRepo.existe(idPatient, idAntecedent)) {
            throw new ServiceException("Le patient a déjà l'antécédent « " + antecedent.getNom() + " ».");
        }
        patientAntecedentRepo.ajouter(idPatient, idAntecedent);
    }

    @Override
    public void retirerDuPatient(Long idPatient, Long idAntecedent) {
        controleAcces.verifierGestion(Droit.ANTECEDENTS);
        patientExistant(idPatient);
        if (!patientAntecedentRepo.retirer(idPatient, idAntecedent)) {
            throw new ServiceException("Cet antécédent n'est pas dans la fiche du patient.");
        }
    }

    // ------------------------------------------------------------------ règles internes

    /** Champs du formulaire, puis CA-11 : le nom n'est enregistré qu'une seule fois dans la liste. */
    private void valider(AntecedentRequest r, Long idExclu) {
        Map<String, String> erreurs = validator.valider(r);
        if (r != null && !erreurs.containsKey("nom") && antecedentRepo.existsByNom(r.nom().trim(), idExclu)) {
            erreurs.put("nom", "Cet antécédent existe déjà dans la liste de référence.");
        }
        if (!erreurs.isEmpty()) {
            throw new ValidationException(erreurs);
        }
    }

    private Antecedent antecedentExistant(Long idAntecedent) {
        if (idAntecedent == null) {
            throw new ServiceException("Aucun antécédent sélectionné.");
        }
        Antecedent antecedent = antecedentRepo.findById(idAntecedent);
        if (antecedent == null) {
            throw new ServiceException("Antécédent introuvable : " + idAntecedent);
        }
        return antecedent;
    }

    private void patientExistant(Long idPatient) {
        if (idPatient == null || patientRepo.findById(idPatient) == null) {
            throw new ServiceException("Patient introuvable.");
        }
    }

    private AntecedentDto versDto(Antecedent a, int nombrePatients) {
        return new AntecedentDto(a.getIdAntecedent(), a.getNom(), a.getCategorie(), nombrePatients);
    }
}
