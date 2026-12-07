package com.dentagest.ui.consultation;

import com.dentagest.dto.consultation.ConsultationDto;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.table.AbstractTableModel;

/** Tableau des consultations d'un dossier : date, diagnostic, total. */
public class ConsultationTableModel extends AbstractTableModel {

    private static final long serialVersionUID = 1L;
    private static final String[] COLONNES = {"Date", "Diagnostic", "Total (MAD)"};
    private static final DateTimeFormatter JOUR = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final DecimalFormat formatPrix = new DecimalFormat("0.00", DecimalFormatSymbols.getInstance(Locale.FRANCE));
    private List<ConsultationDto> consultations = new ArrayList<>();

    public void remplir(List<ConsultationDto> nouvelles) {
        this.consultations = new ArrayList<>(nouvelles);
        fireTableDataChanged();
    }

    public ConsultationDto consultationA(int ligne) {
        return consultations.get(ligne);
    }

    @Override
    public int getRowCount() {
        return consultations.size();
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
        ConsultationDto c = consultations.get(ligne);
        switch (colonne) {
            case 0:
                return c.dateConsultation() == null ? "" : c.dateConsultation().format(JOUR);
            case 1:
                return c.diagnostic() == null ? "" : c.diagnostic();
            default:
                return c.total() == null ? "" : formatPrix.format(c.total());
        }
    }
}
