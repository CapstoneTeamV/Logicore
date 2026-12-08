package com.logicore.model;

import java.util.EnumSet;
import java.util.Set;

/**
 * Καταστάσεις παραγγελίας (Τελικές αποφάσεις, ενότητα 6) και οι επιτρεπτές μεταβάσεις.
 * Αντικαθιστά τις σταθερές 1-5 και τον πίνακα LABELS που ήταν μέσα στη Main.
 *
 * <pre>
 * Καταχωρίστηκε → Σε διεκπεραίωση → Ελέγχθηκε → Φορτώθηκε → Σε μεταφορά → Παραδόθηκε
 * Σε μεταφορά → Δεν παραδόθηκε → Σε διεκπεραίωση (επαναδρομολόγηση, Τ22)
 * Ακυρώθηκε: μόνο από τα στάδια πριν τη «Φορτώθηκε» (Τ18)
 * </pre>
 */
public enum OrderStatus {
    REGISTERED("Καταχωρίστηκε"),
    IN_PROCESS("Σε διεκπεραίωση"),
    CHECKED("Ελέγχθηκε"),
    LOADED("Φορτώθηκε"),
    IN_TRANSIT("Σε μεταφορά"),
    DELIVERED("Παραδόθηκε"),
    NOT_DELIVERED("Δεν παραδόθηκε"),
    CANCELLED("Ακυρώθηκε");

    private final String label;

    OrderStatus(String label) {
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

    /** Οι καταστάσεις στις οποίες επιτρέπεται να περάσει η παραγγελία από αυτή. */
    public Set<OrderStatus> nextAllowed() {
        switch (this) {
            case REGISTERED:
                return EnumSet.of(IN_PROCESS, CANCELLED);
            case IN_PROCESS:
                return EnumSet.of(CHECKED, CANCELLED);
            case CHECKED:
                return EnumSet.of(LOADED, CANCELLED);
            case LOADED:
                return EnumSet.of(IN_TRANSIT);
            case IN_TRANSIT:
                return EnumSet.of(DELIVERED, NOT_DELIVERED);
            case NOT_DELIVERED:
                return EnumSet.of(IN_PROCESS);
            default:
                return EnumSet.noneOf(OrderStatus.class);   // DELIVERED, CANCELLED: τελικές
        }
    }

    public boolean canMoveTo(OrderStatus next) {
        return nextAllowed().contains(next);
    }

    /** Ανοιχτή = οι παλέτες της είναι ακόμη δεσμευμένες σε αυτή (Τ11). */
    public boolean isOpen() {
        return this != DELIVERED && this != CANCELLED;
    }

    /**
     * Ποιος ρόλος κάνει τη μετάβαση προς αυτή την κατάσταση (Τ23):
     * ο Υπάλληλος την καταχώριση και τα ενημερωτικά Παραδόθηκε / Δεν παραδόθηκε,
     * ο Αποθηκάριος όλες τις υπόλοιπες και την ακύρωση.
     */
    public User.Role requiredRole() {
        switch (this) {
            case REGISTERED:
            case DELIVERED:
            case NOT_DELIVERED:
                return User.Role.CLERK;
            default:
                return User.Role.WAREHOUSE;
        }
    }
}
