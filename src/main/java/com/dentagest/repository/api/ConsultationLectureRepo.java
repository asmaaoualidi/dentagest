package com.dentagest.repository.api;

import java.math.BigDecimal;

public interface ConsultationLectureRepo {
    BigDecimal totalActes(Long idConsultation);
    Long dossierDeConsultation(Long idConsultation);
    boolean estTerminee(Long idConsultation);
}
