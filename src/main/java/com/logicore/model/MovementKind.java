package com.logicore.model;

/** Είδος φυσικής κίνησης παλέτας (Τ24): είσοδος, έξοδος, επιστροφή. */
public enum MovementKind {
    IN("Είσοδος"),
    OUT("Έξοδος"),
    RETURN("Επιστροφή");

    private final String label;

    MovementKind(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    /** Στις λίστες επιλογής (π.χ. JComboBox) φαίνεται η ελληνική ετικέτα. */
    @Override
    public String toString() {
        return label;
    }
}
