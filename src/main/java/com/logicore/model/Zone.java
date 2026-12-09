package com.logicore.model;

/**
 * Ζώνη της αποθήκης (Τ13, Ε1). Η ζώνη ADR δέχεται standard και half παλέτες ADR.
 */
public enum Zone {
    STANDARD("Standard"),
    HALF("Half"),
    ADR("ADR");

    private final String label;

    Zone(String label) {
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

    /** Η ζώνη στην οποία πρέπει να μπει μια παλέτα: ADR αν έχει σημαία ADR, αλλιώς η ζώνη του τύπου της. */
    public static Zone forPallet(Pallet pallet) {
        if (pallet.isAdr()) {
            return ADR;
        }
        return pallet.getPalletType() == PalletType.HALF ? HALF : STANDARD;
    }
}
