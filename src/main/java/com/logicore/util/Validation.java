package com.logicore.util;

/**
 * Κοινοί έλεγχοι τιμών για όλες τις κλάσεις του μοντέλου.
 * Πριν υπήρχαν αντιγραμμένοι μέσα στις Customer και User.
 */
public final class Validation {

    private Validation() {
    }

    /** Υποχρεωτικό κείμενο: όχι κενό, έως maxLen χαρακτήρες. Επιστρέφει την τιμή χωρίς κενά στα άκρα. */
    public static String requireText(String value, String field, int maxLen) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + ": είναι υποχρεωτικό");
        }
        String v = value.trim();
        if (v.length() > maxLen) {
            throw new IllegalArgumentException(field + ": έως " + maxLen + " χαρακτήρες");
        }
        return v;
    }

    /** Προαιρετικό κείμενο: το κενό γίνεται null, όπως στη βάση. */
    public static String optionalText(String value, String field, int maxLen) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return requireText(value, field, maxLen);
    }

    /** Ελέγχει ότι μια αναφορά σε αντικείμενο δεν είναι null. */
    public static <T> T requireNonNull(T value, String field) {
        if (value == null) {
            throw new IllegalArgumentException(field + ": είναι υποχρεωτικό");
        }
        return value;
    }

    /** Κείμενο από ακριβώς n ψηφία (ΑΦΜ 9 ψηφία, ΤΚ 5 ψηφία). */
    public static String requireDigits(String value, String field, int n) {
        String v = requireText(value, field, n);
        if (!v.matches("[0-9]{" + n + "}")) {
            throw new IllegalArgumentException(field + ": πρέπει να έχει ακριβώς " + n + " ψηφία");
        }
        return v;
    }
}
