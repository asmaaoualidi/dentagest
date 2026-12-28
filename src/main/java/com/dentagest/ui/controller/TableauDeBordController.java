package com.dentagest.ui.controller;

import com.dentagest.dto.tableaudebord.StatistiquesAdminDto;
import com.dentagest.exceptions.RepositoryException;
import com.dentagest.exceptions.ServiceException;
import com.dentagest.service.api.TableauDeBordService;

/** Reçoit les demandes de la page « Home » de l'administrateur et appelle TableauDeBordService. */
public class TableauDeBordController {

    private final TableauDeBordService service;

    public TableauDeBordController(TableauDeBordService service) {
        this.service = service;
    }

    public Resultat<StatistiquesAdminDto> statistiquesAdministrateur() {
        try {
            return Resultat.ok(service.statistiquesAdministrateur(), null);
        } catch (ServiceException | RepositoryException e) {
            return Resultat.echec(e.getMessage());
        }
    }
}
