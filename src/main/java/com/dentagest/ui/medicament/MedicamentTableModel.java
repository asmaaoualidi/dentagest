package com.dentagest.ui.medicament;

import com.dentagest.dto.catalogue.MedicamentDto;
import java.util.ArrayList;
import java.util.List;
import javax.swing.table.AbstractTableModel;

/** Données du tableau des médicaments : nom, forme, dosage. */
public class MedicamentTableModel extends AbstractTableModel {

    private static final long serialVersionUID = 1L;
    private static final String[] COLONNES = {"Médicament", "Forme", "Dosage"};

    private List<MedicamentDto> medicaments = new ArrayList<>();

    public void remplir(List<MedicamentDto> nouveaux) {
        this.medicaments = new ArrayList<>(nouveaux);
        fireTableDataChanged();
    }

    public MedicamentDto medicamentA(int ligne) {
        return medicaments.get(ligne);
    }

    @Override
    public int getRowCount() {
        return medicaments.size();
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
        MedicamentDto m = medicaments.get(ligne);
        switch (colonne) {
            case 0:
                return m.nom();
            case 1:
                return m.forme() == null ? "" : m.forme();
            default:
                return m.dosage() == null ? "" : m.dosage();
        }
    }
}
