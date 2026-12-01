package com.dentagest.domain;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Acte réalisé pendant une consultation (BF-16). Le prix appliqué est conservé. */
@Data @NoArgsConstructor @AllArgsConstructor
public class ConsultationActe {
    private Long idConsultationActe;
    private Long idConsultation;
    private Long idAct;
    private String nomAct;
    private String numeroDent;
    private BigDecimal prixApplique;
}