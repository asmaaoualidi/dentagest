package com.dentagest.dto.ordonnance;

import java.time.LocalDate;
import java.util.List;

/** Ordonnance avec ses prescriptions. */
public record OrdonnanceDto(Long idOrdonnance, Long idConsultation, LocalDate dateOrdonnance,
                            List<PrescriptionDto> prescriptions) {
}
