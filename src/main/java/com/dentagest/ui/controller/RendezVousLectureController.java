package com.dentagest.ui.controller;

import com.dentagest.dto.rendezvous.RendezVousDossierDto;
import com.dentagest.exceptions.RepositoryException;
import com.dentagest.exceptions.ServiceException;
import com.dentagest.service.api.RendezVousLectureService;
import java.util.List;

/** Reçoit la demande du volet « Rendez-vous » du dossier et appelle RendezVousLectureService. */
public class RendezVousLectureController {

    private final RendezVousLectureService service;

    public RendezVousLectureController(RendezVousLectureService service) {
        this.service = service;
    }

    public Resultat<List<RendezVousDossierDto>> listerDuPatient(Long idPatient) {
        try {
            return Resultat.ok(service.listerDuPatient(idPatient), null);
        } catch (ServiceException | RepositoryException e) {
            return Resultat.echec(e.getMessage());
        }
    }
}
