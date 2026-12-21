package com.dentagest.dto.patient;

import java.util.List;

/**
 * Une page de la liste des patients (comme findPage dans le code du professeur).
 * page commence à 1 ; total = nombre de patients trouvés par la recherche.
 */
public record PatientPageDto(List<PatientDto> patients, int page, int nombrePages, int total) {
}
