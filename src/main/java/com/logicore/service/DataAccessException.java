package com.logicore.service;

/**
 * Η βάση δεδομένων δεν μπόρεσε να γράψει ή να διαβάσει (σύνδεση, περιορισμός του σχήματος).
 * Είναι {@link BusinessRuleException}, ώστε η κονσόλα και το GUI να δείχνουν το μήνυμα όπως κάθε άρνηση.
 */
public class DataAccessException extends BusinessRuleException {

    private static final long serialVersionUID = 1L;

    public DataAccessException(String message, Throwable cause) {
        super(message);
        initCause(cause);
    }
}
