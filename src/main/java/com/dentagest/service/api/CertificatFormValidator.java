package com.dentagest.service.api;

import com.dentagest.dto.certificat.CertificatRequest;
import java.util.Map;

/** Vérifie la saisie d'un certificat : durée de repos jamais négative. */
public interface CertificatFormValidator {
    Map<String, String> valider(CertificatRequest requete);
}
