package com.dentagest.ui.acte;

import com.dentagest.dto.catalogue.ActDto;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.table.AbstractTableModel;

/** Données du tableau des actes : nom et prix de base. */
public class ActeTableModel extends AbstractTableModel {

    private static final long serialVersionUID = 1L;
    private static final String[] COLONNES = {"Acte", "Prix de base (MAD)"};

    private final DecimalFormat formatPrix = new DecimalFormat("0.00", DecimalFormatSymbols.getInstance(Locale.FRANCE));
    private List<ActDto> actes = new ArrayList<>();

    public void remplir(List<ActDto> nouveaux) {
        this.actes = new ArrayList<>(nouveaux);
        fireTableDataChanged();
    }

    public ActDto acteA(int ligne) {
        return actes.get(ligne);
    }

    @Override
    public int getRowCount() {
        return actes.size();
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
        ActDto acte = actes.get(ligne);
        return colonne == 0 ? acte.nom() : formatPrix.format(acte.prixBase());
    }
}