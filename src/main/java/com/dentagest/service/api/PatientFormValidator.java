package com.dentagest.service.api;

import com.dentagest.dto.patient.PatientCreateRequest;
import com.dentagest.dto.patient.PatientUpdateRequest;
import java.util.Map;

/** Contrôle des champs obligatoires du formulaire patient (CA-07). */
public interface PatientFormValidator {

    Map<String, String> valider(PatientCreateRequest request);

    Map<String, String> valider(PatientUpdateRequest request);
}
