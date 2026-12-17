package com.logicore.service;

/** Παραβίαση επιχειρησιακού κανόνα ή δικαιώματος. Το μήνυμα δείχνεται όπως είναι στον χρήστη. */
public class BusinessRuleException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public BusinessRuleException(String message) {
        super(message);
    }
}
