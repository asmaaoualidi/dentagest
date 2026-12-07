package com.dentagest.ui.antecedent;

import com.dentagest.dto.antecedent.AntecedentDto;
import java.util.ArrayList;
import java.util.List;
import javax.swing.table.AbstractTableModel;

/**
 * Modèle d'un tableau d'antécédents.
 * avecNombrePatients = vrai pour la liste de référence (colonne « Patients concernés »).
 */
public class AntecedentTableModel extends AbstractTableModel {

    private static final long serialVersionUID = 1L;

    private final boolean avecNombrePatients;
    private List<AntecedentDto> antecedents = new ArrayList<>();

    public AntecedentTableModel(boolean avecNombrePatients) {
        this.avecNombrePatients = avecNombrePatients;
    }

    public void remplir(List<AntecedentDto> nouveaux) {
        antecedents = new ArrayList<>(nouveaux);
        fireTableDataChanged();
    }

    public AntecedentDto antecedentA(int ligne) {
        return antecedents.get(ligne);
    }

    public List<AntecedentDto> tous() {
        return antecedents;
    }

    @Override
    public int getRowCount() {
        return antecedents.size();
    }

    @Override
    public int getColumnCount() {
        return avecNombrePatients ? 3 : 2;
    }

    @Override
    public String getColumnName(int colonne) {
        switch (colonne) {
            case 0:
                return "Antécédent";
            case 1:
                return "Catégorie";
            default:
                return "Patients concernés";
        }
    }

    @Override
    public Object getValueAt(int ligne, int colonne) {
        AntecedentDto a = antecedents.get(ligne);
        switch (colonne) {
            case 0:
                return a.nom();
            case 1:
                return a.categorie().getLibelle();
            default:
                return a.nombrePatients();
        }
    }
}
