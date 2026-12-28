package com.dentagest.ui.patient;

import com.dentagest.dto.patient.PatientDto;
import com.dentagest.ui.controller.PatientController;
import java.util.ArrayList;
import java.util.List;
import javax.swing.table.AbstractTableModel;

/**
 * Modèle du tableau E-02 : CIN, nom, prénom, naissance, téléphone.
 * La colonne « Médecin traitant » de la maquette sera ajoutée avec le dossier médical, en fin de projet.
 */
public class PatientTableModel extends AbstractTableModel {

    private static final long serialVersionUID = 1L;

    private static final String[] COLONNES = {"CIN", "Nom", "Prénom", "Naissance", "Téléphone", "Médecin traitant"};

    private List<PatientDto> patients = new ArrayList<>();

    public void remplir(List<PatientDto> nouveauxPatients) {
        patients = new ArrayList<>(nouveauxPatients);
        fireTableDataChanged();
    }

    public PatientDto patientA(int ligne) {
        return patients.get(ligne);
    }

    @Override
    public int getRowCount() {
        return patients.size();
    }

    @Override
    public int getColumnCount() {
        return COLONNES.length;
    }

    @Override
    public String getColumnName(int colonne) {
        return COLONNES[colonne];
    }

    @Override
    public Object getValueAt(int ligne, int colonne) {
        PatientDto p = patients.get(ligne);
        switch (colonne) {
            case 0:
                return p.cin();
            case 1:
                return p.nom();
            case 2:
                return p.prenom();
            case 3:
                return p.dateNaissance() == null ? "—" : PatientController.FORMAT_DATE.format(p.dateNaissance());
            case 4:
                return p.telephone() == null ? "—" : p.telephone();
            case 5: // maquette E-02 du cahier des charges
                return p.nomMedecinTraitant() == null ? "—" : p.nomMedecinTraitant();
            default:
                return "";
        }
    }
}
