package com.dentagest.ui.utilisateur;

import com.dentagest.dto.utilisateur.UserDto;
import java.util.ArrayList;
import java.util.List;
import javax.swing.table.AbstractTableModel;

/** Modèle du tableau des comptes : une ligne par UserDto. */
public class UtilisateurTableModel extends AbstractTableModel {

    private static final long serialVersionUID = 1L;

    private static final String[] COLONNES = {"Nom", "Prénom", "Login", "Rôle", "Cabinet", "Téléphone", "Statut"};
    public static final int COLONNE_STATUT = 6;

    private List<UserDto> comptes = new ArrayList<>();

    public void remplir(List<UserDto> nouveauxComptes) {
        comptes = new ArrayList<>(nouveauxComptes);
        fireTableDataChanged();
    }

    public UserDto compteA(int ligne) {
        return comptes.get(ligne);
    }

    @Override
    public int getRowCount() {
        return comptes.size();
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
        UserDto c = comptes.get(ligne);
        switch (colonne) {
            case 0:
                return c.nom();
            case 1:
                return c.prenom();
            case 2:
                return c.login();
            case 3:
                return c.estMedecin() ? "Médecin • " + c.specialite() : c.role().getLibelle();
            case 4:
                return c.nomCabinet() == null ? "—" : c.nomCabinet();
            case 5:
                return c.telephone() == null ? "—" : c.telephone();
            case 6:
                return c.statut();
            default:
                return "";
        }
    }
}
