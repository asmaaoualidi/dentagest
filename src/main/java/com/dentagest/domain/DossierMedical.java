
package com.dentagest.domain;

import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DossierMedical {

    private Long idDossier;
    private Long idPatient;
    private LocalDate dateCreation;
    private String observations;
}
