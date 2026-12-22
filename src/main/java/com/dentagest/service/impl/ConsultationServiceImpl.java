package com.dentagest.service.impl;

import com.dentagest.domain.Act;
import com.dentagest.domain.Consultation;
import com.dentagest.domain.ConsultationActe;
import com.dentagest.dto.consultation.ActeRealiseRequest;
import com.dentagest.dto.consultation.ConsultationActeDto;
import com.dentagest.dto.consultation.ConsultationCreateRequest;
import com.dentagest.dto.consultation.ConsultationDto;
import com.dentagest.dto.consultation.ConsultationUpdateRequest;
import com.dentagest.exceptions.ServiceException;
import com.dentagest.exceptions.ValidationException;
import com.dentagest.repository.api.ActRepo;
import com.dentagest.repository.api.ConsultationRepo;
import com.dentagest.securite.ControleAcces;
import com.dentagest.securite.Droit;
import com.dentagest.service.api.ConsultationFormValidator;
import com.dentagest.service.api.ConsultationService;
import com.dentagest.service.transaction.JdbcTransactionManager;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Consultations et actes réalisés (BF-15 à BF-17) : le médecin gère, avec contrôle des droits (BF-04). */
public class ConsultationServiceImpl implements ConsultationService {

    private final ConsultationRepo consultationRepo;
    private final ActRepo actRepo;
    private final ConsultationFormValidator validator;
    private final ControleAcces controleAcces;
    private final JdbcTransactionManager transactions;

    public ConsultationServiceImpl(ConsultationRepo consultationRepo, ActRepo actRepo,
                                   ConsultationFormValidator validator, ControleAcces controleAcces,
                                   JdbcTransactionManager transactions) {
        this.consultationRepo = consultationRepo;
        this.actRepo = actRepo;
        this.validator = validator;
        this.controleAcces = controleAcces;
        this.transactions = transactions;
    }

    @Override
    public List<ConsultationDto> listerParDossier(Long idDossier) {
        controleAcces.verifierConsultation(Droit.CONSULTATIONS);
        if (idDossier == null) {
            throw new ServiceException("Aucun dossier sélectionné.");
        }
        List<ConsultationDto> dtos = new ArrayList<>();
        for (Consultation c : consultationRepo.findByDossier(idDossier)) {
            dtos.add(versDto(c));
        }
        return dtos;
    }

    @Override
    public ConsultationDto trouverParId(Long idConsultation) {
        controleAcces.verifierConsultation(Droit.CONSULTATIONS);
        return versDto(consultationExistante(idConsultation));
    }

    @Override
    public ConsultationDto creer(ConsultationCreateRequest r) {
        return creerAvecActes(r, List.of());
    }

    /** Tout ou rien : si un acte échoue, la consultation n'est pas enregistrée. */
    @Override
    public ConsultationDto creerAvecActes(ConsultationCreateRequest r, List<Long> idActs) {
        controleAcces.verifierGestion(Droit.CONSULTATIONS);
        Map<String, String> erreurs = validator.valider(r);
        if (!erreurs.isEmpty()) {
            throw new ValidationException(erreurs);
        }
        Consultation c = new Consultation();
        c.setIdDossier(r.idDossier());
        c.setIdMedecin(r.idMedecin());
        c.setDateConsultation(r.dateConsultation());
        c.setDiagnostic(texteOuNull(r.diagnostic()));
        c.setRemarque(texteOuNull(r.remarque()));
        List<Act> actesChoisis = new ArrayList<>();
        for (Long idAct : idActs) {
            Act act = actRepo.findById(idAct);
            if (act == null) {
                throw new ServiceException("Acte introuvable : " + idAct);
            }
            actesChoisis.add(act);
        }
        Long id = transactions.executer(() -> {
            Long idConsultation = consultationRepo.save(c).getIdConsultation();
            for (Act act : actesChoisis) {
                ConsultationActe realise = new ConsultationActe();
                realise.setIdConsultation(idConsultation);
                realise.setIdAct(act.getIdAct());
                realise.setPrixApplique(act.getPrixBase());
                consultationRepo.ajouterActe(realise);
            }
            consultationRepo.recalculerTotal(idConsultation);
            return idConsultation;
        });
        return versDto(consultationExistante(id));
    }

    @Override
    public ConsultationDto modifier(ConsultationUpdateRequest r) {
        controleAcces.verifierGestion(Droit.CONSULTATIONS);
        Map<String, String> erreurs = validator.valider(r);
        if (!erreurs.isEmpty()) {
            throw new ValidationException(erreurs);
        }
        Consultation c = consultationExistante(r.idConsultation());
        verifierNonTerminee(c.getIdConsultation());
        c.setDateConsultation(r.dateConsultation());
        c.setDiagnostic(texteOuNull(r.diagnostic()));
        c.setRemarque(texteOuNull(r.remarque()));
        consultationRepo.update(c);
        return versDto(c);
    }

    /** BF-16 / BF-17 : l'acte est ajouté et le total recalculé dans la même transaction. */
    @Override
    public ConsultationDto ajouterActe(ActeRealiseRequest r) {
        controleAcces.verifierGestion(Droit.CONSULTATIONS);
        Map<String, String> erreurs = validator.valider(r);
        if (!erreurs.isEmpty()) {
            throw new ValidationException(erreurs);
        }
        Consultation consultation = consultationExistante(r.idConsultation());
        verifierNonTerminee(consultation.getIdConsultation());
        Act act = actRepo.findById(r.idAct());
        if (act == null) {
            throw new ServiceException("Acte introuvable : " + r.idAct());
        }
        ConsultationActe realise = new ConsultationActe();
        realise.setIdConsultation(consultation.getIdConsultation());
        realise.setIdAct(act.getIdAct());
        realise.setNumeroDent(texteOuNull(r.numeroDent()));
        // Prix appliqué conservé (CA-16) : celui saisi, sinon le prix de base du catalogue au moment de l'ajout.
        BigDecimal prix = r.prixApplique() != null ? r.prixApplique() : act.getPrixBase();
        realise.setPrixApplique(prix);

        transactions.executer(() -> {
            consultationRepo.ajouterActe(realise);
            consultationRepo.recalculerTotal(consultation.getIdConsultation());
            return null;
        });
        return versDto(consultationExistante(consultation.getIdConsultation()));
    }

    @Override
    public ConsultationDto retirerActe(Long idConsultation, Long idConsultationActe) {
        controleAcces.verifierGestion(Droit.CONSULTATIONS);
        Consultation consultation = consultationExistante(idConsultation);
        verifierNonTerminee(consultation.getIdConsultation());
        boolean appartient = false;
        for (ConsultationActe a : consultation.getActes()) {
            if (a.getIdConsultationActe().equals(idConsultationActe)) {
                appartient = true;
                break;
            }
        }
        if (!appartient) {
            throw new ServiceException("Cet acte n'appartient pas à la consultation.");
        }
        transactions.executer(() -> {
            consultationRepo.supprimerActe(idConsultationActe);
            consultationRepo.recalculerTotal(idConsultation);
            return null;
        });
        return versDto(consultationExistante(idConsultation));
    }

    @Override
    public boolean estTerminee(Long idConsultation) {
        controleAcces.verifierConsultation(Droit.CONSULTATIONS);
        return consultationRepo.estTerminee(idConsultation);
    }

    @Override
    public void terminer(Long idConsultation) {
        controleAcces.verifierGestion(Droit.CONSULTATIONS);
        consultationExistante(idConsultation);
        consultationRepo.terminer(idConsultation);
    }

    private void verifierNonTerminee(Long idConsultation) {
        if (consultationRepo.estTerminee(idConsultation)) {
            throw new ServiceException("Consultation terminée : elle n'est plus modifiable.");
        }
    }

    private Consultation consultationExistante(Long idConsultation) {
        if (idConsultation == null) {
            throw new ServiceException("Aucune consultation sélectionnée.");
        }
        Consultation c = consultationRepo.findById(idConsultation);
        if (c == null) {
            throw new ServiceException("Consultation introuvable : " + idConsultation);
        }
        return c;
    }

    private String texteOuNull(String texte) {
        return ReglesSaisie.estVide(texte) ? null : texte.trim();
    }

    private ConsultationDto versDto(Consultation c) {
        List<ConsultationActeDto> actes = new ArrayList<>();
        for (ConsultationActe a : c.getActes()) {
            actes.add(new ConsultationActeDto(a.getIdConsultationActe(), a.getIdAct(), a.getNomAct(),
                    a.getNumeroDent(), a.getPrixApplique()));
        }
        return new ConsultationDto(c.getIdConsultation(), c.getIdDossier(), c.getIdMedecin(),
                c.getDateConsultation(), c.getDiagnostic(), c.getRemarque(), c.getTotal(), actes);
    }
}