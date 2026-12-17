package com.logicore.model;

import static com.logicore.util.Validation.requireNonNull;
import static com.logicore.util.Validation.requireText;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Παραλαβή: αναγγελία και είσοδος παλετών ενός πελάτη στην αποθήκη.
 * Αναγγέλλει ο Υπάλληλος, παραλαμβάνει ο Αποθηκάριος, ακύρωση μόνο πριν φτάσουν (Τ17, Τ18).
 *
 * <p>Η είσοδος από κονσόλα (readInteger, readString...) έφυγε από εδώ και είναι
 * στο {@code com.logicore.ui.ConsoleInput}.
 */
public class Receipt {

    private Integer receiptId;
    private String receiptCode;
    private Customer customer;
    private ReceiptStatus status = ReceiptStatus.ANNOUNCED;
    private int expectedPallets;              // πόσες δήλωσε ο πελάτης ότι θα φέρει
    private LocalDateTime announcedAt;
    private User createdBy;
    private LocalDateTime receivedAt;
    private User receivedBy;
    private final List<Pallet> pallets = new ArrayList<>();

    public Receipt() {
    }

    public Receipt(String receiptCode, Customer customer, int expectedPallets, User createdBy) {
        this.receiptCode = requireText(receiptCode, "Κωδικός παραλαβής", 20);
        this.customer = requireNonNull(customer, "Πελάτης");
        this.createdBy = requireNonNull(createdBy, "Χρήστης");
        if (expectedPallets <= 0) {
            throw new IllegalArgumentException("Οι αναμενόμενες παλέτες πρέπει να είναι πάνω από 0");
        }
        this.expectedPallets = expectedPallets;
        this.announcedAt = LocalDateTime.now();
    }

    /** Προσθέτει παλέτα στην παραλαβή και ενημερώνει και την παλέτα (pallet.receipt). */
    /**
     * Παραλαβή όπως είναι αποθηκευμένη στη βάση (για τον DAO): κρατά τον αρχικό χρόνο αναγγελίας
     * και την κατάσταση, χωρίς να ξαναπεράσει από τους ελέγχους μετάβασης.
     */
    public static Receipt restore(Integer id, String code, Customer customer, int expectedPallets,
                                  User createdBy, LocalDateTime announcedAt) {
        Receipt r = new Receipt(code, customer, expectedPallets, createdBy);
        r.receiptId = id;
        r.announcedAt = requireNonNull(announcedAt, "Χρόνος αναγγελίας");
        return r;
    }

    /** Κατάσταση και στοιχεία παραλαβής από τη βάση (για τον DAO). */
    public void restoreState(ReceiptStatus loadedStatus, LocalDateTime loadedReceivedAt, User loadedReceivedBy) {
        this.status = requireNonNull(loadedStatus, "Κατάσταση παραλαβής");
        this.receivedAt = loadedReceivedAt;
        this.receivedBy = loadedReceivedBy;
    }

    public void addPallet(Pallet pallet) {
        requireNonNull(pallet, "Παλέτα");
        if (!pallet.getCustomer().equals(customer)) {
            throw new IllegalArgumentException("Η παλέτα ανήκει σε άλλον πελάτη");
        }
        pallets.add(pallet);
        pallet.setReceipt(this);
    }

    /** Ολοκληρώνει την παραλαβή. */
    public void markReceived(User receiver) {
        if (status != ReceiptStatus.ANNOUNCED) {
            throw new IllegalStateException("Η παραλαβή " + receiptCode + " είναι " + status.getLabel());
        }
        this.receivedBy = requireNonNull(receiver, "Χρήστης");
        this.receivedAt = LocalDateTime.now();
        this.status = ReceiptStatus.RECEIVED;
    }

    /** Ακύρωση αναγγελίας: μόνο πριν φτάσουν οι παλέτες (Τ18). */
    public void cancel() {
        if (status != ReceiptStatus.ANNOUNCED) {
            throw new IllegalStateException("Ακύρωση μόνο πριν την παραλαβή. Η " + receiptCode + " είναι "
                    + status.getLabel());
        }
        this.status = ReceiptStatus.CANCELLED;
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

    public ReceiptStatus getStatus() {
        return status;
    }

    public int getExpectedPallets() {
        return expectedPallets;
    }

    public LocalDateTime getAnnouncedAt() {
        return announcedAt;
    }

    public User getCreatedBy() {
        return createdBy;
    }

    public LocalDateTime getReceivedAt() {
        return receivedAt;
    }

    public User getReceivedBy() {
        return receivedBy;
    }

    /** Οι παλέτες της παραλαβής (μόνο για ανάγνωση: προσθήκη με addPallet). */
    public List<Pallet> getPallets() {
        return Collections.unmodifiableList(pallets);
    }

    @Override
    public String toString() {
        return receiptCode + " " + customer.getCustomerCode() + " " + status.getLabel()
                + " (" + pallets.size() + "/" + expectedPallets + " παλέτες)";
    }
}
