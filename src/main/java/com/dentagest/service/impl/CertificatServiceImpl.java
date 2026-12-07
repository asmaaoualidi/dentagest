package com.dentagest.service.impl;

import com.dentagest.domain.Certificat;
import com.dentagest.dto.certificat.CertificatDto;
import com.dentagest.dto.certificat.CertificatRequest;
import com.dentagest.exceptions.ServiceException;
import com.dentagest.exceptions.ValidationException;
import com.dentagest.repository.api.CertificatRepo;
import com.dentagest.repository.api.ConsultationRepo;
import com.dentagest.securite.ControleAcces;
import com.dentagest.securite.Droit;
import com.dentagest.service.api.CertificatFormValidator;
import com.dentagest.service.api.CertificatService;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Certificats médicaux (BF-22) : le médecin gère ; la durée de repos n'est jamais négative (CA-22). */
public class CertificatServiceImpl implements CertificatService {

    private final CertificatRepo certificatRepo;
    private final ConsultationRepo consultationRepo;
    private final CertificatFormValidator validator;
    private final ControleAcces controleAcces;

    public CertificatServiceImpl(CertificatRepo certificatRepo, ConsultationRepo consultationRepo,
                                 CertificatFormValidator validator, ControleAcces controleAcces) {
        this.certificatRepo = certificatRepo;
        this.consultationRepo = consultationRepo;
        this.validator = validator;
        this.controleAcces = controleAcces;
    }

    @Override
    public CertificatDto creer(CertificatRequest r) {
        controleAcces.verifierGestion(Droit.CERTIFICATS);
        Map<String, String> erreurs = validator.valider(r);
        if (erreurs.isEmpty() && consultationRepo.findById(r.idConsultation()) == null) {
            erreurs.put("idConsultation", "Consultation introuvable : " + r.idConsultation());
        }
        if (!erreurs.isEmpty()) {
            throw new ValidationException(erreurs);
        }
        Certificat c = new Certificat();
        c.setIdConsultation(r.idConsultation());
        c.setDateCertificat(LocalDate.now());
        c.setDureeRepos(r.dureeRepos());
        c.setContenu(r.contenu().trim());
        return versDto(certificatRepo.save(c));
    }

    @Override
    public List<CertificatDto> listerParConsultation(Long idConsultation) {
        controleAcces.verifierConsultation(Droit.CERTIFICATS);
        if (idConsultation == null) {
            throw new ServiceException("Aucune consultation sélectionnée.");
        }
        List<CertificatDto> dtos = new ArrayList<>();
        for (Certificat c : certificatRepo.findByConsultation(idConsultation)) {
            dtos.add(versDto(c));
        }
        return dtos;
    }

    /** Partagé avec SoinsLectureServiceImpl. */
    static CertificatDto versDto(Certificat c) {
        return new CertificatDto(c.getIdCertificat(), c.getIdConsultation(), c.getDateCertificat(),
                c.getDureeRepos(), c.getContenu());
    }
}
