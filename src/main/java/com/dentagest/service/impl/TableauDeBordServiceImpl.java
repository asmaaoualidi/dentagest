package com.dentagest.service.impl;

import com.dentagest.domain.TypeRole;
import com.dentagest.dto.tableaudebord.StatistiquesAdminDto;
import com.dentagest.repository.api.TableauDeBordRepo;
import com.dentagest.securite.ControleAcces;
import com.dentagest.securite.Droit;
import com.dentagest.service.api.TableauDeBordService;

/**
 * Rassemble les comptages du tableau de bord de l'administrateur.
 * Le droit est vérifié ici, dans le service, même si le menu est déjà masqué (CA-04).
 */
public class TableauDeBordServiceImpl implements TableauDeBordService {

    private final TableauDeBordRepo repo;
    private final ControleAcces controleAcces;

    public TableauDeBordServiceImpl(TableauDeBordRepo repo, ControleAcces controleAcces) {
        this.repo = repo;
        this.controleAcces = controleAcces;
    }

    @Override
    public StatistiquesAdminDto statistiquesAdministrateur() {
        controleAcces.verifierGestion(Droit.COMPTES);
        return new StatistiquesAdminDto(
                repo.compterComptes("ACTIF"),
                repo.compterComptes("DESACTIVE"),
                repo.compterComptesActifs(TypeRole.MEDECIN.name()),
                repo.compterCabinets(),
                repo.statistiquesParCabinet());
    }
}
