package com.dentagest.dto.ordonnance;

import java.util.List;

/** Création d'une ordonnance (BF-19) : au moins une prescription. */
public record OrdonnanceCreateRequest(Long idConsultation, List<PrescriptionRequest> prescriptions) {
}
