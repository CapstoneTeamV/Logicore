package com.logicore.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Παλέτα πελάτη μέσα στην αποθήκη. */
public class Pallet {

    /** Τύπος παλέτας. */
    public enum Type {
        EURO("Ευρωπαλέτα 120x80"),
        HALF_EURO("Μισή παλέτα 60x80");

        private final String label;

        Type(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }
    }

    /** Κατάσταση παλέτας. */
    public enum Status {
        IN_STOCK("Σε απόθεμα"),
        ON_HOLD("Δεσμευμένη"),
        DAMAGED("Κατεστραμμένη"),
        SHIPPED("Εξήλθε");

        private final String label;

        Status(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }
    }

    private Integer   palletId;     // null μέχρι να αποθηκευτεί
    private String    palletCode;   // π.χ. SSCC ή εσωτερικός κωδικός
    private Customer  customer;     // σε ποιον ανήκει
    private Type      type;
    private Status    status = Status.IN_STOCK;
    private LocalDate entryDate;
    private LocalDate exitDate;     // null όσο είναι στην αποθήκη

    public Pallet() {
    }

    public Pallet(String palletCode, Customer customer, Type type, LocalDate entryDate) {
        if (palletCode == null || palletCode.isBlank()) {
            throw new IllegalArgumentException("Κωδικός παλέτας: είναι υποχρεωτικός");
        }
        if (customer == null || type == null || entryDate == null) {
            throw new IllegalArgumentException("Πελάτης, τύπος και ημερομηνία εισόδου είναι υποχρεωτικά");
        }
        this.palletCode = palletCode.trim();
        this.customer = customer;
        this.type = type;
        this.entryDate = entryDate;
    }

    /** Έξοδος από την αποθήκη. */
    public void exit(LocalDate date) {
        if (status == Status.SHIPPED) {
            throw new IllegalStateException("Η παλέτα " + palletCode + " έχει ήδη εξέλθει");
        }
        if (date == null || date.isBefore(entryDate)) {
            throw new IllegalArgumentException("Η ημερομηνία εξόδου δεν μπορεί να είναι πριν την είσοδο");
        }
        this.exitDate = date;
        this.status = Status.SHIPPED;
    }

    /** Παλετοημέρες μέχρι τη δοθείσα ημερομηνία (ή μέχρι την έξοδο). */
    public long palletDays(LocalDate until) {
        LocalDate end = exitDate != null ? exitDate : until;
        return ChronoUnit.DAYS.between(entryDate, end) + 1;
    }

    public Integer getPalletId() {
        return palletId;
    }

    public void setPalletId(Integer palletId) {
        this.palletId = palletId;
    }

    public String getPalletCode() {
        return palletCode;
    }

    public Customer getCustomer() {
        return customer;
    }

    public Type getType() {
        return type;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public LocalDate getEntryDate() {
        return entryDate;
    }

    public LocalDate getExitDate() {
        return exitDate;
    }
}
