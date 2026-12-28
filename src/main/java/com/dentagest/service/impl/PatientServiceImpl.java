package com.dentagest.service.impl;

import com.dentagest.domain.DossierMedical;
import com.dentagest.domain.Patient;
import com.dentagest.dto.patient.PatientCreateRequest;
import com.dentagest.dto.patient.PatientDto;
import com.dentagest.dto.patient.PatientPageDto;
import com.dentagest.dto.patient.PatientUpdateRequest;
import com.dentagest.exceptions.ServiceException;
import com.dentagest.exceptions.ValidationException;
import com.dentagest.repository.api.DossierMedicalRepo;
import com.dentagest.repository.api.PatientRepo;
import com.dentagest.securite.ControleAcces;
import com.dentagest.securite.Droit;
import com.dentagest.securite.UtilisateurCourant;
import com.dentagest.service.api.PatientFormValidator;
import com.dentagest.service.api.PatientService;
import com.dentagest.service.transaction.JdbcTransactionManager;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Gestion des patients (BF-07) avec contrôle des droits (BF-04).
 * BF-08 : chaque nouveau patient reçoit son dossier médical dans la même transaction.
 */
public class PatientServiceImpl implements PatientService {

    private final PatientRepo patientRepo;
    private final DossierMedicalRepo dossierRepo;
    private final PatientFormValidator validator;
    private final ControleAcces controleAcces;
    private final JdbcTransactionManager transactions;

    public PatientServiceImpl(PatientRepo patientRepo, DossierMedicalRepo dossierRepo,
                              PatientFormValidator validator, ControleAcces controleAcces,
                              JdbcTransactionManager transactions) {
        this.patientRepo = patientRepo;
        this.dossierRepo = dossierRepo;
        this.validator = validator;
        this.controleAcces = controleAcces;
        this.transactions = transactions;
    }

    @Override
    public List<PatientDto> lister() {
        return rechercher("");
    }

    /** Seuls les patients du cabinet de l'utilisateur connecté sont trouvés. */
    @Override
    public List<PatientDto> rechercher(String motCle) {
        controleAcces.verifierConsultation(Droit.PATIENTS);
        String mot = ReglesSaisie.estVide(motCle) ? "" : motCle;
        return versDtos(patientRepo.rechercher(mot, cabinetCourant()));
    }

    @Override
    public PatientPageDto listerPage(int page, int taille, String motCle) {
        controleAcces.verifierConsultation(Droit.PATIENTS);
        if (taille < 1) {
            throw new ServiceException("La taille d'une page doit être positive.");
        }
        Long idCabinet = cabinetCourant();
        int total = patientRepo.compter(motCle, idCabinet);
        int nombrePages = Math.max(1, (total + taille - 1) / taille); // division arrondie au-dessus
        int pageValide = Math.min(Math.max(page, 1), nombrePages);
        int debut = (pageValide - 1) * taille;
        List<PatientDto> patients = versDtos(patientRepo.rechercherPage(motCle, idCabinet, debut, taille));
        return new PatientPageDto(patients, pageValide, nombrePages, total);
    }

    @Override
    public PatientDto trouverParId(Long idPatient) {
        controleAcces.verifierConsultation(Droit.PATIENTS);
        return versDtos(List.of(patientExistant(idPatient))).get(0);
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

        // BF-08 : le patient et son dossier médical sont créés dans UNE transaction.
        // CA-08 : si la création du dossier échoue, la transaction est annulée
        // (rollback) et le patient n'est pas enregistré non plus.
        Long idCabinet = cabinetCourant(); // le dossier est géré par le cabinet de l'utilisateur connecté
        Patient cree = transactions.executer(() -> {
            Patient enregistre = patientRepo.save(patient);
            DossierMedical dossier = new DossierMedical(null, enregistre.getIdPatient(), LocalDate.now(), null, null,
                    idCabinet);
            dossierRepo.save(dossier);
            return enregistre;
        });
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
        DossierMedical dossier = patient == null ? null : dossierRepo.findByPatient(idPatient);
        // Un patient d'un autre cabinet est traité comme introuvable : on ne révèle pas qu'il existe.
        if (patient == null || dossier == null || !dossier.getIdCabinet().equals(cabinetCourant())) {
            throw new ServiceException("Patient introuvable : " + idPatient);
        }
        return patient;
    }

    /** Cabinet de l'utilisateur connecté ; un compte sans cabinet ne voit aucun patient. */
    private Long cabinetCourant() {
        Long idCabinet = UtilisateurCourant.getIdCabinet();
        if (idCabinet == null) {
            throw new ServiceException("Votre compte n'est rattaché à aucun cabinet : demandez à l'administrateur.");
        }
        return idCabinet;
    }

    /** Patients vers DTO, avec le nom de leur médecin traitant lu en une seule requête. */
    private List<PatientDto> versDtos(List<Patient> patients) {
        List<Long> ids = new ArrayList<>();
        for (Patient patient : patients) {
            ids.add(patient.getIdPatient());
        }
        Map<Long, String> medecins = dossierRepo.nomsMedecinsTraitants(ids);
        List<PatientDto> dtos = new ArrayList<>();
        for (Patient p : patients) {
            dtos.add(new PatientDto(p.getIdPatient(), p.getCin(), p.getNom(), p.getPrenom(), p.getDateNaissance(),
                    p.getSexe(), p.getTelephone(), p.getAdresse(), medecins.get(p.getIdPatient())));
        }
        return dtos;
    }

    private PatientDto versDto(Patient p) {
        return new PatientDto(p.getIdPatient(), p.getCin(), p.getNom(), p.getPrenom(), p.getDateNaissance(),
                p.getSexe(), p.getTelephone(), p.getAdresse());
    }
}
