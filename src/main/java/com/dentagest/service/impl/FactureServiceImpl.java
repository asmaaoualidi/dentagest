package com.dentagest.service.impl;


import com.dentagest.domain.Facture;
import com.dentagest.domain.SituationFinanciere;
import com.dentagest.domain.StatutFacture;
import com.dentagest.dto.facture.ConsultationFacturableDto;
import com.dentagest.exceptions.FinanceException;
import com.dentagest.repository.api.ConsultationLectureRepo;
import com.dentagest.repository.api.FactureRepo;
import com.dentagest.repository.api.PaiementRepo;
import com.dentagest.repository.api.SituationFinanciereRepo;
import com.dentagest.service.api.FactureService;
import com.dentagest.service.api.SituationFinanciereService;
import com.dentagest.util.AccessControl;
import com.dentagest.util.Action;
import com.dentagest.util.FinanceRules;
import com.dentagest.util.Tx;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public class FactureServiceImpl implements FactureService {

    private final FactureRepo factureRepo;
    private final PaiementRepo paiementRepo;
    private final SituationFinanciereRepo situationRepo;
    private final ConsultationLectureRepo consultationRepo;
    private final SituationFinanciereService situationService;

    /** RG-06 : une consultation génère au plus une facture ; montant = total des actes. */
    @Override
    public Facture creerDepuisConsultation(String role, Long idConsultation) {
        AccessControl.exiger(role, Action.FACTURER);
        return Tx.execute(() -> {
            if (factureRepo.findByConsultation(idConsultation) != null) {
                throw new FinanceException("Cette consultation a déjà une facture (une seule par consultation).");
            }
            Long idDossier = consultationRepo.dossierDeConsultation(idConsultation);
            if (idDossier == null) {
                throw new FinanceException("Consultation introuvable.");
            }
            if (!consultationRepo.estTerminee(idConsultation)) {
                throw new FinanceException("Terminez la consultation avant d'établir sa facture.");
            }

            BigDecimal montant = FinanceRules.arrondir(consultationRepo.totalActes(idConsultation));
            if (montant.signum() <= 0) {
                throw new FinanceException("La consultation ne contient aucun acte facturable.");
            }
            SituationFinanciere situation = situationRepo.findOrCreate(idDossier);
            LocalDate aujourdhui = LocalDate.now();
            String numero = FinanceRules.numeroFacture(aujourdhui.getYear(),
                    factureRepo.prochaineSequence(aujourdhui.getYear()));
            Facture facture = factureRepo.save(Facture.builder()
                    .numero(numero)
                    .dateFacture(aujourdhui)
                    .montant(montant)
                    .statut(StatutFacture.NON_PAYEE)
                    .idSituation(situation.getIdSituation())
                    .idConsultation(idConsultation)
                    .build());
            situationService.recalculer(situation.getIdSituation());
            return facture;
        });
    }

    @Override
    public Facture trouver(String role, Long idFacture) {
        AccessControl.exiger(role, Action.FACTURER);
        return Tx.execute(() -> {
            Facture f = factureRepo.findById(idFacture);
            if (f == null) {
                throw new FinanceException("Facture introuvable.");
            }
            return f;
        });
    }

    @Override
    public List<Facture> listerParDossier(String role, Long idDossier) {
        AccessControl.exiger(role, Action.FACTURER);
        return Tx.execute(() -> factureRepo.findByDossier(idDossier));
    }

    @Override
    public List<ConsultationFacturableDto> consultationsAFacturer(String role, Long idDossier) {
        AccessControl.exiger(role, Action.FACTURER);
        return Tx.execute(() -> factureRepo.findConsultationsAFacturer(idDossier));
    }

    /** Annulation (pas de suppression) ; refusée si un paiement existe déjà. */
    @Override
    public void annuler(String role, Long idFacture) {
        AccessControl.exiger(role, Action.FACTURER);
        Tx.execute(() -> {
            Facture f = factureRepo.findByIdForUpdate(idFacture);
            if (f == null) {
                throw new FinanceException("Facture introuvable.");
            }
            if (f.getStatut() == StatutFacture.ANNULEE) {
                return null;
            }
            if (paiementRepo.totalPayeFacture(idFacture).signum() > 0) {
                throw new FinanceException("Impossible d'annuler une facture qui a déjà reçu un paiement.");
            }
            factureRepo.updateStatut(idFacture, StatutFacture.ANNULEE);
            situationService.recalculer(f.getIdSituation());
            return null;
        });
    }
}
