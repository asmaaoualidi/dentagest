package com.dentagest.dto.ordonnance;

/** Une ligne saisie pour une ordonnance (BF-20). La quantité doit être strictement positive. */
public record PrescriptionRequest(Long idMedicament, Integer quantite, String posologie) {
}
