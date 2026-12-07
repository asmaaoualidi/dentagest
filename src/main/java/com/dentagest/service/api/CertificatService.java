package com.dentagest.service.api;

import com.dentagest.dto.certificat.CertificatDto;
import com.dentagest.dto.certificat.CertificatRequest;
import java.util.List;

/** Certificats médicaux (BF-22). Le médecin gère. */
public interface CertificatService {
    CertificatDto creer(CertificatRequest requete);

    List<CertificatDto> listerParConsultation(Long idConsultation);
}
