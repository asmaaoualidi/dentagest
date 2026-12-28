package com.dentagest.ui.tableaudebord;

import com.dentagest.dto.tableaudebord.LigneCabinetDto;
import java.util.ArrayList;
import java.util.List;
import javax.swing.table.AbstractTableModel;

/** Modèle du tableau « Par cabinet » : une ligne par LigneCabinetDto. */
public class LigneCabinetTableModel extends AbstractTableModel {

    private static final long serialVersionUID = 1L;

    private static final String[] COLONNES = {"Cabinet", "Comptes actifs", "Médecins", "Secrétaires"};

    private List<LigneCabinetDto> lignes = new ArrayList<>();

    public void remplir(List<LigneCabinetDto> nouvellesLignes) {
        lignes = new ArrayList<>(nouvellesLignes);
        fireTableDataChanged();
    }

    @Override
    public int getRowCount() {
        return lignes.size();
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
    public Class<?> getColumnClass(int colonne) {
        return colonne == 0 ? String.class : Integer.class; // les nombres sont alignés à droite
    }

    @Override
    public Object getValueAt(int ligne, int colonne) {
        LigneCabinetDto l = lignes.get(ligne);
        switch (colonne) {
            case 0: return l.nomCabinet();
            case 1: return l.comptesActifs();
            case 2: return l.medecins();
            default: return l.secretaires();
        }
    }
}
