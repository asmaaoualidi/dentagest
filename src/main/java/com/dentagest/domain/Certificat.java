package com.dentagest.domain;

import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Certificat médical lié à une consultation (BF-22). La durée de repos n'est jamais négative. */
@Data @NoArgsConstructor @AllArgsConstructor
public class Certificat {
    private Long idCertificat;
    private Long idConsultation;
    private LocalDate dateCertificat;
    private int dureeRepos;
    private String contenu;
}