package com.logicore.model;

/** Μέγεθος φορτηγού (Τ19): δύο μεγέθη. */
public enum TruckType {
    SMALL("Μικρό"),
    LARGE("Μεγάλο");

    private final String label;

    TruckType(String label) {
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
