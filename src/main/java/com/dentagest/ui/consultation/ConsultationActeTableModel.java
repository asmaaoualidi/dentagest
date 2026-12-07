package com.dentagest.ui.consultation;

import com.dentagest.dto.consultation.ConsultationActeDto;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.table.AbstractTableModel;

/** Tableau des actes réalisés pendant une consultation : acte, dent, prix appliqué. */
public class ConsultationActeTableModel extends AbstractTableModel {

    private static final long serialVersionUID = 1L;
    private static final String[] COLONNES = {"Acte", "Dent", "Prix appliqué (MAD)"};

    private final DecimalFormat formatPrix = new DecimalFormat("0.00", DecimalFormatSymbols.getInstance(Locale.FRANCE));
    private List<ConsultationActeDto> actes = new ArrayList<>();

    public void remplir(List<ConsultationActeDto> nouveaux) {
        this.actes = new ArrayList<>(nouveaux);
        fireTableDataChanged();
    }

    public ConsultationActeDto acteA(int ligne) {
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
        ConsultationActeDto a = actes.get(ligne);
        switch (colonne) {
            case 0:
                return a.nomAct();
            case 1:
                return a.numeroDent() == null ? "-" : a.numeroDent();
            default:
                return formatPrix.format(a.prixApplique());
        }
    }
}
