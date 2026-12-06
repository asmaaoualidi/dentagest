package com.dentagest.domain;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Ordonnance liée à une consultation (BF-19). Elle contient au moins une prescription. */
@Data @NoArgsConstructor @AllArgsConstructor
public class Ordonnance {
    private Long idOrdonnance;
    private Long idConsultation;
    private LocalDate dateOrdonnance;
    private List<Prescription> prescriptions = new ArrayList<>();
}