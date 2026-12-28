package com.dentagest.ui.dossier;

import com.dentagest.dto.rendezvous.RendezVousDossierDto;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.table.AbstractTableModel;

/** Modèle du tableau du volet « Rendez-vous » : une ligne par rendez-vous du patient. */
public class RendezVousDossierTableModel extends AbstractTableModel {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final String[] COLONNES = {"Date et heure", "Médecin", "Motif", "Statut"};

    private List<RendezVousDossierDto> rendezVous = new ArrayList<>();

    public void remplir(List<RendezVousDossierDto> nouveaux) {
        rendezVous = new ArrayList<>(nouveaux);
        fireTableDataChanged();
    }

    @Override
    public int getRowCount() {
        return rendezVous.size();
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
        RendezVousDossierDto r = rendezVous.get(ligne);
        switch (colonne) {
            case 0: return r.dateHeure().format(FORMAT);
            case 1: return r.nomMedecin();
            case 2: return r.motif() == null || r.motif().isBlank() ? "—" : r.motif();
            default: return statutEnClair(r.statut());
        }
    }

    /** Le statut est écrit en toutes lettres (charte graphique). */
    private static String statutEnClair(String statut) {
        if (statut == null) {
            return "—";
        }
        switch (statut.toUpperCase()) {
            case "PLANIFIE": return "Prévu";
            case "CONFIRME": return "Confirmé";
            case "TERMINE": return "Terminé";
            case "ANNULE": return "Annulé";
            default: return statut;
        }
    }
}
