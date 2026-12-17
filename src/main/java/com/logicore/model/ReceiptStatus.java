package com.logicore.model;

/**
 * Κατάσταση παραλαβής (Τ18). Πριν ήταν abstract κλάση με ένα enum μέσα της.
 */
public enum ReceiptStatus {
    ANNOUNCED("Αναγγέλθηκε"),
    RECEIVED("Παραλήφθηκε"),
    CANCELLED("Ακυρώθηκε");

    private final String label;

    ReceiptStatus(String label) {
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
