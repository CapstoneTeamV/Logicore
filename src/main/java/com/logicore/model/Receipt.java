package com.logicore.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Παραλαβή παλετών από πελάτη, αντιστοιχεί στον πίνακα l_receipts. */
public class Receipt {

    /** Κατάσταση παραλαβής, ίδια σειρά με τον πίνακα l_receiptstatus (1..3). */
    public enum Status {
        ANNOUNCED("Σε αναμονή"),
        RECEIVED("Παραλήφθηκε"),
        CANCELLED("Ακυρώθηκε");

        private final String label;

        Status(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }
    }

    private Integer       receiptId;    // null μέχρι να αποθηκευτεί
    private String        receiptCode;
    private Customer      customer;
    private User          createdBy;
    private User          receivedBy;   // null μέχρι την παραλαβή
    private Status        status = Status.ANNOUNCED;
    private LocalDateTime announcedAt = LocalDateTime.now();
    private LocalDateTime receivedAt;
    private final List<Pallet> pallets = new ArrayList<>();

    public Receipt() {
    }

    public Receipt(String receiptCode, Customer customer, User createdBy) {
        if (receiptCode == null || receiptCode.isBlank() || customer == null || createdBy == null) {
            throw new IllegalArgumentException("Κωδικός, πελάτης και χρήστης είναι υποχρεωτικά");
        }
        this.receiptCode = receiptCode.trim();
        this.customer = customer;
        this.createdBy = createdBy;
    }

    /** Προσθήκη παλέτας στην αναγγελία, πριν την παραλαβή. */
    public void addPallet(Pallet p) {
        if (status != Status.ANNOUNCED) {
            throw new IllegalStateException(receiptCode + ": η παραλαβή έχει κλείσει");
        }
        if (p == null || p.getCustomer() != customer) {
            throw new IllegalArgumentException("Η παλέτα πρέπει να ανήκει στον ίδιο πελάτη");
        }
        pallets.add(p);
    }

    /** Ολοκλήρωση παραλαβής από αποθηκάριο. */
    public void receive(User by) {
        if (status != Status.ANNOUNCED) {
            throw new IllegalStateException(receiptCode + ": δεν είναι σε αναμονή");
        }
        if (pallets.isEmpty()) {
            throw new IllegalStateException(receiptCode + ": δεν έχει παλέτες");
        }
        this.receivedBy = by;
        this.receivedAt = LocalDateTime.now();
        this.status = Status.RECEIVED;
    }

    public void cancel() {
        if (status != Status.ANNOUNCED) {
            throw new IllegalStateException(receiptCode + ": ακυρώνεται μόνο όσο είναι σε αναμονή");
        }
        this.status = Status.CANCELLED;
    }

    public Integer getReceiptId() {
        return receiptId;
    }

    public void setReceiptId(Integer receiptId) {
        this.receiptId = receiptId;
    }

    public String getReceiptCode() {
        return receiptCode;
    }

    public Customer getCustomer() {
        return customer;
    }

    public User getCreatedBy() {
        return createdBy;
    }

    public User getReceivedBy() {
        return receivedBy;
    }

    public Status getStatus() {
        return status;
    }

    public LocalDateTime getAnnouncedAt() {
        return announcedAt;
    }

    public LocalDateTime getReceivedAt() {
        return receivedAt;
    }

    public List<Pallet> getPallets() {
        return Collections.unmodifiableList(pallets);
    }
}
