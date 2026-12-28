package com.dentagest.service.impl;

import com.dentagest.domain.DossierMedical;
import com.dentagest.dto.rendezvous.RendezVousDossierDto;
import com.dentagest.exceptions.ServiceException;
import com.dentagest.repository.api.DossierMedicalRepo;
import com.dentagest.repository.api.RendezVousLectureRepo;
import com.dentagest.securite.ControleAcces;
import com.dentagest.securite.Droit;
import com.dentagest.securite.UtilisateurCourant;
import com.dentagest.service.api.RendezVousLectureService;
import java.util.List;

/**
 * Volet « Rendez-vous » du dossier médical : liste les rendez-vous d'un patient.
 * Deux contrôles : le droit Rendez-vous (secrétaire et médecin), et le patient doit être du même cabinet.
 */
public class RendezVousLectureServiceImpl implements RendezVousLectureService {

    private final RendezVousLectureRepo rendezVousRepo;
    private final DossierMedicalRepo dossierRepo;
    private final ControleAcces controleAcces;

    public RendezVousLectureServiceImpl(RendezVousLectureRepo rendezVousRepo, DossierMedicalRepo dossierRepo,
                                        ControleAcces controleAcces) {
        this.rendezVousRepo = rendezVousRepo;
        this.dossierRepo = dossierRepo;
        this.controleAcces = controleAcces;
    }

    @Override
    public List<RendezVousDossierDto> listerDuPatient(Long idPatient) {
        controleAcces.verifierConsultation(Droit.RENDEZ_VOUS);
        if (idPatient == null) {
            throw new ServiceException("Aucun patient sélectionné.");
        }
        DossierMedical dossier = dossierRepo.findByPatient(idPatient);
        // Le patient d'un autre cabinet n'est pas accessible.
        if (dossier == null || !dossier.getIdCabinet().equals(UtilisateurCourant.getIdCabinet())) {
            throw new ServiceException("Ce patient n'a pas de dossier médical dans votre cabinet.");
        }
        return rendezVousRepo.findByPatient(idPatient);
    }
}
