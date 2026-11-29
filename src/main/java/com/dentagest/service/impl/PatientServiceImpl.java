package com.dentagest.service.impl;

import com.dentagest.domain.Patient;
import com.dentagest.dto.patient.PatientCreateRequest;
import com.dentagest.dto.patient.PatientDto;
import com.dentagest.dto.patient.PatientUpdateRequest;
import com.dentagest.exceptions.ServiceException;
import com.dentagest.exceptions.ValidationException;
import com.dentagest.repository.api.PatientRepo;
import com.dentagest.securite.ControleAcces;
import com.dentagest.securite.Droit;
import com.dentagest.service.api.PatientFormValidator;
import com.dentagest.service.api.PatientService;
import com.dentagest.service.transaction.JdbcTransactionManager;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Gestion des patients (BF-07) avec contrôle des droits (BF-04). */
public class PatientServiceImpl implements PatientService {

    private final PatientRepo patientRepo;
    private final PatientFormValidator validator;
    private final ControleAcces controleAcces;
    private final JdbcTransactionManager transactions;

    public PatientServiceImpl(PatientRepo patientRepo, PatientFormValidator validator,
                              ControleAcces controleAcces, JdbcTransactionManager transactions) {
        this.patientRepo = patientRepo;
        this.validator = validator;
        this.controleAcces = controleAcces;
        this.transactions = transactions;
    }

    @Override
    public List<PatientDto> lister() {
        controleAcces.verifierConsultation(Droit.PATIENTS);
        return versDtos(patientRepo.findAll());
    }

    @Override
    public List<PatientDto> rechercher(String motCle) {
        controleAcces.verifierConsultation(Droit.PATIENTS);
        if (ReglesSaisie.estVide(motCle)) {
            return versDtos(patientRepo.findAll());
        }
        return versDtos(patientRepo.rechercher(motCle));
    }

    @Override
    public PatientDto trouverParId(Long idPatient) {
        controleAcces.verifierConsultation(Droit.PATIENTS);
        return versDto(patientExistant(idPatient));
    }

    @Override
    public PatientDto creer(PatientCreateRequest r) {
        controleAcces.verifierGestion(Droit.PATIENTS);
        Map<String, String> erreurs = validator.valider(r);
        verifierCinUnique(erreurs, r == null ? null : r.cin(), null);
        if (!erreurs.isEmpty()) {
            throw new ValidationException(erreurs);
        }
        Patient patient = new Patient();
        remplir(patient, r.cin(), r.nom(), r.prenom(), r.telephone(), r.adresse());
        patient.setDateNaissance(r.dateNaissance());
        patient.setSexe(r.sexe());

        // La création se fait déjà dans une transaction.
        // Sprint 3 (BF-08, avec Mohamed) : le dossier médical sera créé ici, dans la même transaction,
        // pour que « si la création du dossier échoue, le patient ne soit pas enregistré » (CA-08).
        Patient cree = transactions.executer(() -> patientRepo.save(patient));
        return versDto(cree);
    }

    @Override
    public PatientDto modifier(PatientUpdateRequest r) {
        controleAcces.verifierGestion(Droit.PATIENTS);
        Map<String, String> erreurs = validator.valider(r);
        if (r != null && r.idPatient() != null) {
            verifierCinUnique(erreurs, r.cin(), r.idPatient());
        }
        if (!erreurs.isEmpty()) {
            throw new ValidationException(erreurs);
        }
        Patient patient = patientExistant(r.idPatient());
        remplir(patient, r.cin(), r.nom(), r.prenom(), r.telephone(), r.adresse());
        patient.setDateNaissance(r.dateNaissance());
        patient.setSexe(r.sexe());
        patientRepo.update(patient);
        return versDto(patient);
    }

    private void verifierCinUnique(Map<String, String> erreurs, String cin, Long idExclu) {
        if (!erreurs.containsKey("cin") && !ReglesSaisie.estVide(cin)
                && patientRepo.existsByCin(cin.trim(), idExclu)) {
            erreurs.put("cin", "Ce CIN appartient déjà à un autre patient.");
        }
    }

    private void remplir(Patient p, String cin, String nom, String prenom, String telephone, String adresse) {
        p.setCin(cin.trim().toUpperCase());
        p.setNom(nom.trim());
        p.setPrenom(prenom.trim());
        p.setTelephone(ReglesSaisie.estVide(telephone) ? null : ReglesSaisie.sansEspaces(telephone.trim()));
        p.setAdresse(ReglesSaisie.estVide(adresse) ? null : adresse.trim());
    }

    private Patient patientExistant(Long idPatient) {
        if (idPatient == null) {
            throw new ServiceException("Aucun patient sélectionné.");
        }
        Patient patient = patientRepo.findById(idPatient);
        if (patient == null) {
            throw new ServiceException("Patient introuvable : " + idPatient);
        }
        return patient;
    }

    private List<PatientDto> versDtos(List<Patient> patients) {
        List<PatientDto> dtos = new ArrayList<>();
        for (Patient patient : patients) {
            dtos.add(versDto(patient));
        }
        return dtos;
    }

    private PatientDto versDto(Patient p) {
        return new PatientDto(p.getIdPatient(), p.getCin(), p.getNom(), p.getPrenom(), p.getDateNaissance(),
                p.getSexe(), p.getTelephone(), p.getAdresse());
    }
}
