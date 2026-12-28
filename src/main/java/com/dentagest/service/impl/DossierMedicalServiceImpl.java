package com.dentagest.service.impl;

import com.dentagest.domain.DossierMedical;
import com.dentagest.domain.Medecin;
import com.dentagest.domain.TypeRole;
import com.dentagest.domain.User;
import com.dentagest.dto.dossier.DossierMedicalDto;
import com.dentagest.dto.dossier.MedecinChoixDto;
import com.dentagest.exceptions.ServiceException;
import com.dentagest.exceptions.ValidationException;
import com.dentagest.repository.api.DossierMedicalRepo;
import com.dentagest.repository.api.UserRepo;
import com.dentagest.securite.ControleAcces;
import com.dentagest.securite.Droit;
import com.dentagest.securite.UtilisateurCourant;
import com.dentagest.service.api.DossierMedicalService;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Dossier médical du patient (BF-09, BF-10).
 * Droits : DOSSIER_MEDICAL (secrétaire : consulter la partie administrative ; médecin : gérer).
 * Le médecin traitant se choisit avec le droit PATIENTS (secrétaire et médecin, CA-09).
 */
public class DossierMedicalServiceImpl implements DossierMedicalService {

    private static final int OBSERVATIONS_MAX = 2000;

    private final DossierMedicalRepo dossierRepo;
    private final UserRepo userRepo;
    private final ControleAcces controleAcces;

    public DossierMedicalServiceImpl(DossierMedicalRepo dossierRepo, UserRepo userRepo, ControleAcces controleAcces) {
        this.dossierRepo = dossierRepo;
        this.userRepo = userRepo;
        this.controleAcces = controleAcces;
    }

    @Override
    public DossierMedicalDto trouverParPatient(Long idPatient) {
        controleAcces.verifierConsultation(Droit.DOSSIER_MEDICAL);
        return versDto(dossierDuPatient(idPatient));
    }

    @Override
    public List<MedecinChoixDto> listerMedecins() {
        controleAcces.verifierConsultation(Droit.DOSSIER_MEDICAL);
        List<MedecinChoixDto> medecins = new ArrayList<>();
        for (User user : userRepo.findByRole(TypeRole.MEDECIN)) {
            // Seuls les médecins actifs du même cabinet peuvent être médecin traitant.
            if (user.estActif() && memeCabinet(user)) {
                String specialite = user instanceof Medecin m ? m.getSpecialite() : null;
                medecins.add(new MedecinChoixDto(user.getIdUser(), user.getNomComplet(), specialite));
            }
        }
        return medecins;
    }

    @Override
    public DossierMedicalDto choisirMedecinTraitant(Long idPatient, Long idMedecin) {
        controleAcces.verifierGestion(Droit.PATIENTS);
        DossierMedical dossier = dossierDuPatient(idPatient);
        if (idMedecin != null) {
            // CA-09 : le médecin traitant est choisi parmi les comptes ayant le rôle médecin (et actifs).
            User medecin = userRepo.findById(idMedecin);
            if (medecin == null || medecin.getTypeRole() != TypeRole.MEDECIN || !medecin.estActif()
                    || !memeCabinet(medecin)) {
                throw new ValidationException(Map.of("medecin", "Choisissez un médecin actif de votre cabinet."));
            }
        }
        dossierRepo.updateMedecinTraitant(dossier.getIdDossier(), idMedecin);
        return trouverParPatient(idPatient);
    }

    @Override
    public DossierMedicalDto modifierObservations(Long idPatient, String observations) {
        controleAcces.verifierGestion(Droit.DOSSIER_MEDICAL); // médecin seulement
        String texte = observations == null ? "" : observations.trim();
        if (texte.length() > OBSERVATIONS_MAX) {
            throw new ValidationException(Map.of("observations",
                    "Les observations ne doivent pas dépasser " + OBSERVATIONS_MAX + " caractères."));
        }
        DossierMedical dossier = dossierDuPatient(idPatient);
        dossierRepo.updateObservations(dossier.getIdDossier(), texte.isEmpty() ? null : texte);
        return trouverParPatient(idPatient);
    }

    // ------------------------------------------------------------------ outils

    private DossierMedical dossierDuPatient(Long idPatient) {
        DossierMedical dossier = dossierRepo.findByPatient(idPatient);
        // Le dossier d'un patient d'un autre cabinet n'est pas accessible.
        if (dossier == null || !dossier.getIdCabinet().equals(UtilisateurCourant.getIdCabinet())) {
            throw new ServiceException("Ce patient n'a pas de dossier médical dans votre cabinet.");
        }
        return dossier;
    }

    private DossierMedicalDto versDto(DossierMedical dossier) {
        String nomMedecin = null;
        if (dossier.getIdMedecinTraitant() != null) {
            User medecin = userRepo.findById(dossier.getIdMedecinTraitant());
            nomMedecin = medecin == null ? null : "Dr " + medecin.getNomComplet();
        }
        // BNF-02 : la secrétaire ne voit pas les observations médicales.
        String observations = controleAcces.peutGerer(Droit.DOSSIER_MEDICAL) ? dossier.getObservations() : null;
        return new DossierMedicalDto(dossier.getIdDossier(), dossier.getIdPatient(), dossier.getDateCreation(),
                dossier.getIdMedecinTraitant(), nomMedecin, observations);
    }

    /** Vrai si le compte appartient au cabinet de l'utilisateur connecté. */
    private static boolean memeCabinet(User user) {
        return user.getIdCabinet() != null && user.getIdCabinet().equals(UtilisateurCourant.getIdCabinet());
    }
}
