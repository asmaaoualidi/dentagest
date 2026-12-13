package com.dentagest.service.impl;

import com.dentagest.domain.Certificat;
import com.dentagest.domain.Ordonnance;
import com.dentagest.dto.certificat.CertificatDto;
import com.dentagest.dto.ordonnance.OrdonnanceDto;
import com.dentagest.exceptions.ServiceException;
import com.dentagest.repository.api.CertificatRepo;
import com.dentagest.repository.api.OrdonnanceRepo;
import com.dentagest.securite.ControleAcces;
import com.dentagest.securite.Droit;
import com.dentagest.service.api.SoinsLectureService;
import java.util.ArrayList;
import java.util.List;

/** Lecture des ordonnances et certificats d'un dossier, pour le dossier médical complet (BF-10). */
public class SoinsLectureServiceImpl implements SoinsLectureService {

    private final OrdonnanceRepo ordonnanceRepo;
    private final CertificatRepo certificatRepo;
    private final ControleAcces controleAcces;

    public SoinsLectureServiceImpl(OrdonnanceRepo ordonnanceRepo, CertificatRepo certificatRepo,
                                   ControleAcces controleAcces) {
        this.ordonnanceRepo = ordonnanceRepo;
        this.certificatRepo = certificatRepo;
        this.controleAcces = controleAcces;
    }

    @Override
    public List<OrdonnanceDto> listerOrdonnancesParDossier(Long idDossier) {
        controleAcces.verifierConsultation(Droit.ORDONNANCES);
        exiger(idDossier);
        List<OrdonnanceDto> dtos = new ArrayList<>();
        for (Ordonnance o : ordonnanceRepo.findByDossier(idDossier)) {
            dtos.add(OrdonnanceServiceImpl.versDto(o));
        }
        return dtos;
    }

    @Override
    public List<CertificatDto> listerCertificatsParDossier(Long idDossier) {
        controleAcces.verifierConsultation(Droit.CERTIFICATS);
        exiger(idDossier);
        List<CertificatDto> dtos = new ArrayList<>();
        for (Certificat c : certificatRepo.findByDossier(idDossier)) {
            dtos.add(CertificatServiceImpl.versDto(c));
        }
        return dtos;
    }

    private void exiger(Long idDossier) {
        if (idDossier == null) {
            throw new ServiceException("Aucun dossier sélectionné.");
        }
    }
}
