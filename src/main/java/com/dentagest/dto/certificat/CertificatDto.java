package com.dentagest.dto.certificat;

import java.time.LocalDate;

/** Certificat renvoyé aux écrans et au PDF. */
public record CertificatDto(Long idCertificat, Long idConsultation, LocalDate dateCertificat,
                            int dureeRepos, String contenu) {
}
