package com.dentagest.service.api;

import com.dentagest.dto.consultation.ActeRealiseRequest;
import com.dentagest.dto.consultation.ConsultationCreateRequest;
import com.dentagest.dto.consultation.ConsultationDto;
import com.dentagest.dto.consultation.ConsultationUpdateRequest;
import java.util.List;

/** Consultations et actes réalisés (BF-15 à BF-17). */
public interface ConsultationService {

    /** Consultations d'un dossier, de la plus récente à la plus ancienne (utilisé par le dossier médical, BF-10). */
    List<ConsultationDto> listerParDossier(Long idDossier);

    ConsultationDto trouverParId(Long idConsultation);

    ConsultationDto creer(ConsultationCreateRequest requete);

    ConsultationDto modifier(ConsultationUpdateRequest requete);

    /** Ajoute un acte et recalcule le total (BF-16, BF-17). Renvoie la consultation à jour. */
    ConsultationDto ajouterActe(ActeRealiseRequest requete);

    /** Retire un acte et recalcule le total. Renvoie la consultation à jour. */
    ConsultationDto retirerActe(Long idConsultation, Long idConsultationActe);

    /** Vrai si la consultation est terminée. */
    boolean estTerminee(Long idConsultation);

    /** Termine la consultation : ensuite, ni elle ni ses actes ne sont modifiables. */
    void terminer(Long idConsultation);

    /** Crée la consultation et ses actes (au prix de base) dans une seule transaction. */
    ConsultationDto creerAvecActes(ConsultationCreateRequest requete, java.util.List<Long> idActs);
}