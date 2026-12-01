package com.dentagest.domain;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Acte du catalogue des soins (BF-18). Le prix de base est strictement positif. */
@Data @NoArgsConstructor @AllArgsConstructor
public class Act {
        private Long idAct;
        private String nom;
        private BigDecimal prixBase;
}