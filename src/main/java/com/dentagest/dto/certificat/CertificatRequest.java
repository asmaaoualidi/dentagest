package com.dentagest.dto.certificat;

/** Création d'un certificat médical (BF-22). La durée de repos n'est jamais négative. */
public record CertificatRequest(Long idConsultation, Integer dureeRepos, String contenu) {
}
