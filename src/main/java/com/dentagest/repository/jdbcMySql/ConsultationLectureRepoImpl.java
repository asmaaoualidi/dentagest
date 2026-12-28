package com.dentagest.repository.jdbcMySql;

import com.dentagest.repository.api.ConsultationLectureRepo;
import com.dentagest.util.Jdbc;
import java.math.BigDecimal;

public class ConsultationLectureRepoImpl extends BaseRepo implements ConsultationLectureRepo {

    /** Total des actes d'une consultation = somme des prix appliqués. */
    @Override
    public BigDecimal totalActes(Long idConsultation) {
        return sql(() -> Jdbc.sum(cx(), "SELECT SUM(prixApplique) FROM consultation_acte WHERE consultation_id = ?",
                idConsultation));
    }
    @Override
    public boolean estTerminee(Long idConsultation) {
        return sql(() -> Jdbc.queryOne(cx(), "SELECT terminee FROM consultation WHERE id = ?", rs -> rs.getBoolean(1), idConsultation).orElse(false));
    }
    @Override
    public Long dossierDeConsultation(Long idConsultation) {
        return sql(() -> Jdbc.queryOne(cx(), "SELECT dossier_id FROM consultation WHERE id = ?",
                rs -> rs.getLong(1), idConsultation).orElse(null));
    }
}