package com.dentagest.ui.consultation;

import java.awt.Component;
import java.util.function.Function;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JComboBox;
import javax.swing.JList;

/** Petit outil : choisir le texte affiché dans une liste déroulante d'objets (DTO). */
final class Rendus {

    private Rendus() {
    }

    static <T> void texte(JComboBox<T> liste, Function<T, String> libelle) {
        liste.setRenderer(new DefaultListCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            @SuppressWarnings("unchecked")
            public Component getListCellRendererComponent(JList<?> l, Object valeur, int index,
                                                          boolean selection, boolean focus) {
                String texte = valeur == null ? "" : libelle.apply((T) valeur);
                return super.getListCellRendererComponent(l, texte, index, selection, focus);
            }
        });
    }
}
