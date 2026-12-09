package com.logicore.model;

/**
 * Τύπος παλέτας (Τ8). Η ισοδυναμία χώρου σε θέσεις standard είναι 1 standard = 2 half (Τ9).
 * Αντικαθιστά τα Strings "EURO_PALLET", "HALF_EURO_PALLET", "HALF_PALLET" των παλιών κλάσεων.
 */
public enum PalletType {
    STANDARD("Standard", 1.0),
    HALF("Half", 0.5);

    private final String label;
    private final double equivalent;

    PalletType(String label, double equivalent) {
        this.label = label;
        this.equivalent = equivalent;
    }

    public String getLabel() {
        return label;
    }

    /** Στις λίστες επιλογής (π.χ. JComboBox) φαίνεται η ελληνική ετικέτα. */
    @Override
    public String toString() {
        return label;
    }

    /** Πόσες θέσεις standard πιάνει (1.0 ή 0.5). Με αυτό μετριέται η χωρητικότητα του φορτηγού. */
    public double getEquivalent() {
        return equivalent;
    }
}
