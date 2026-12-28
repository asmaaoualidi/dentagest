package com.dentagest.repository.api;

import com.dentagest.domain.Consultation;
import com.dentagest.domain.ConsultationActe;
import java.math.BigDecimal;
import java.util.List;

/**
 * Accès aux tables consultation et consultation_acte.
 * Pour ajouter un acte ET recalculer le total, le service appelle ces méthodes
 * dans JdbcTransactionManager.executer(...).
 */
public interface ConsultationRepo extends CrudRepo<Consultation, Long> {

    /** Consultations d'un dossier, de la plus récente à la plus ancienne (BF-10). */
    List<Consultation> findByDossier(Long idDossier);

    ConsultationActe ajouterActe(ConsultationActe acte);

    boolean supprimerActe(Long idConsultationActe);

    List<ConsultationActe> findActes(Long idConsultation);

    /** Recalcule et enregistre total = somme des prix appliqués (BF-17), puis le renvoie. */
    BigDecimal recalculerTotal(Long idConsultation);

    /** Vrai si la consultation a été terminée : elle n'est plus modifiable. */
    boolean estTerminee(Long idConsultation);

    void terminer(Long idConsultation);

    /** Prénom et nom du médecin de la consultation, ou null s'il est introuvable. */
    String nomMedecin(Long idConsultation);
}