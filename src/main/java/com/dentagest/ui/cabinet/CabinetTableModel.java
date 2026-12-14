package com.dentagest.ui.cabinet;

import com.dentagest.dto.cabinet.CabinetDto;
import java.util.ArrayList;
import java.util.List;
import javax.swing.table.AbstractTableModel;

/** Modèle du tableau des cabinets : une ligne par CabinetDto. */
public class CabinetTableModel extends AbstractTableModel {

    private static final long serialVersionUID = 1L;

    private static final String[] COLONNES = {"Nom", "Adresse", "Téléphone", "Email", "ICE"};

    private List<CabinetDto> cabinets = new ArrayList<>();

    public void remplir(List<CabinetDto> nouveauxCabinets) {
        cabinets = new ArrayList<>(nouveauxCabinets);
        fireTableDataChanged();
    }

    public CabinetDto cabinetA(int ligne) {
        return cabinets.get(ligne);
    }

    @Override
    public int getRowCount() {
        return cabinets.size();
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
        CabinetDto c = cabinets.get(ligne);
        switch (colonne) {
            case 0:
                return c.nom();
            case 1:
                return c.adresse();
            case 2:
                return c.telephone();
            case 3:
                return c.email() == null ? "—" : c.email();
            case 4:
                return c.ice();
            default:
                return "";
        }
    }
}
