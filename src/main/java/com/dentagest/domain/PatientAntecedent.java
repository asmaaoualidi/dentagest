
package com.dentagest.domain;

import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PatientAntecedent {

    private Long idPatientAntecedent;
    private Long idPatient;
    private Long idAntecedent;
    private LocalDate dateAjout;
    private String details;
}
