package com.dentagest.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Consultation d'un patient (BF-15). Le total est la somme des prix appliqués (BF-17). */
@Data @NoArgsConstructor @AllArgsConstructor
public class Consultation {
    private Long idConsultation;
    private Long idDossier;
    private Long idMedecin;
    private LocalDate dateConsultation;
    private String diagnostic;
    private String remarque;
    private BigDecimal total;
    private List<ConsultationActe> actes = new ArrayList<>();
}