package com.dentagest.service.impl;

import com.dentagest.domain.Ordonnance;
import com.dentagest.domain.Prescription;
import com.dentagest.dto.ordonnance.OrdonnanceCreateRequest;
import com.dentagest.dto.ordonnance.OrdonnanceDto;
import com.dentagest.dto.ordonnance.PrescriptionDto;
import com.dentagest.dto.ordonnance.PrescriptionRequest;
import com.dentagest.exceptions.ServiceException;
import com.dentagest.exceptions.ValidationException;
import com.dentagest.repository.api.ConsultationRepo;
import com.dentagest.repository.api.MedicamentRepo;
import com.dentagest.repository.api.OrdonnanceRepo;
import com.dentagest.securite.ControleAcces;
import com.dentagest.securite.Droit;
import com.dentagest.service.api.OrdonnanceFormValidator;
import com.dentagest.service.api.OrdonnanceService;
import com.dentagest.service.transaction.JdbcTransactionManager;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Ordonnances et prescriptions (BF-19, BF-20) : le médecin gère, tout est enregistré en une transaction. */
public class OrdonnanceServiceImpl implements OrdonnanceService {

    private final OrdonnanceRepo ordonnanceRepo;
    private final MedicamentRepo medicamentRepo;
    private final ConsultationRepo consultationRepo;
    private final OrdonnanceFormValidator validator;
    private final ControleAcces controleAcces;
    private final JdbcTransactionManager transactions;

    public OrdonnanceServiceImpl(OrdonnanceRepo ordonnanceRepo, MedicamentRepo medicamentRepo,
                                 ConsultationRepo consultationRepo, OrdonnanceFormValidator validator,
                                 ControleAcces controleAcces, JdbcTransactionManager transactions) {
        this.ordonnanceRepo = ordonnanceRepo;
        this.medicamentRepo = medicamentRepo;
        this.consultationRepo = consultationRepo;
        this.validator = validator;
        this.controleAcces = controleAcces;
        this.transactions = transactions;
    }

    @Override
    public OrdonnanceDto creer(OrdonnanceCreateRequest r) {
        controleAcces.verifierGestion(Droit.ORDONNANCES);
        Map<String, String> erreurs = validator.valider(r);
        if (erreurs.isEmpty()) {
            verifierExistence(erreurs, r);
        }
        if (!erreurs.isEmpty()) {
            throw new ValidationException(erreurs);
        }
        // L'en-tête et toutes les prescriptions sont enregistrés ensemble : tout ou rien.
        Long idOrdonnance = transactions.executer(() -> {
            Ordonnance ordonnance = new Ordonnance();
            ordonnance.setIdConsultation(r.idConsultation());
            ordonnance.setDateOrdonnance(LocalDate.now());
            Ordonnance enregistree = ordonnanceRepo.save(ordonnance);
            for (PrescriptionRequest ligne : r.prescriptions()) {
                Prescription p = new Prescription();
                p.setIdOrdonnance(enregistree.getIdOrdonnance());
                p.setIdMedicament(ligne.idMedicament());
                p.setQuantite(ligne.quantite());
                p.setPosologie(ReglesSaisie.estVide(ligne.posologie()) ? null : ligne.posologie().trim());
                ordonnanceRepo.ajouterPrescription(p);
            }
            return enregistree.getIdOrdonnance();
        });
        Ordonnance relue = ordonnanceRepo.findById(idOrdonnance);
        if (relue == null) {
            throw new ServiceException("Ordonnance introuvable après enregistrement : " + idOrdonnance);
        }
        return versDto(relue);
    }

    @Override
    public List<OrdonnanceDto> listerParConsultation(Long idConsultation) {
        controleAcces.verifierConsultation(Droit.ORDONNANCES);
        if (idConsultation == null) {
            throw new ServiceException("Aucune consultation sélectionnée.");
        }
        List<OrdonnanceDto> dtos = new ArrayList<>();
        for (Ordonnance o : ordonnanceRepo.findByConsultation(idConsultation)) {
            dtos.add(versDto(o));
        }
        return dtos;
    }

    private void verifierExistence(Map<String, String> erreurs, OrdonnanceCreateRequest r) {
        if (consultationRepo.findById(r.idConsultation()) == null) {
            erreurs.put("idConsultation", "Consultation introuvable : " + r.idConsultation());
        }
        int numero = 1;
        for (PrescriptionRequest ligne : r.prescriptions()) {
            if (medicamentRepo.findById(ligne.idMedicament()) == null) {
                erreurs.put("medicament" + numero, "Ligne " + numero + " : médicament introuvable.");
            }
            numero++;
        }
    }

    /** Partagé avec SoinsLectureServiceImpl. */
    static OrdonnanceDto versDto(Ordonnance o) {
        List<PrescriptionDto> lignes = new ArrayList<>();
        for (Prescription p : o.getPrescriptions()) {
            lignes.add(new PrescriptionDto(p.getIdMedicament(), p.getNomMedicament(),
                    p.getQuantite(), p.getPosologie()));
        }
        return new OrdonnanceDto(o.getIdOrdonnance(), o.getIdConsultation(), o.getDateOrdonnance(), lignes);
    }
}
