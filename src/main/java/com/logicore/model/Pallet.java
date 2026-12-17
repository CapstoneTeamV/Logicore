package com.logicore.model;

import static com.logicore.util.Validation.requireNonNull;
import static com.logicore.util.Validation.requireText;

import java.util.Objects;

/**
 * Παλέτα (Item), η μονάδα που διαχειρίζεται το σύστημα (Τ6).
 *
 * <p>Κλειδί: πελάτης + κωδικός παλέτας (Τ7, Τ11), γι' αυτό τα equals/hashCode
 * συγκρίνουν αυτά τα δύο. Ο κωδικός ανατίθεται εσωτερικά κατά την παραλαβή.
 * Ενοποιεί τις παλιές Pallet.java και palletv2.java.
 *
 * <p>Οι ημερομηνίες εισόδου και εξόδου δεν κρατιούνται εδώ: βγαίνουν από τις
 * κινήσεις της παλέτας (Τ26), βλ. {@link PalletMovement}.
 */
public class Pallet {

    private Customer customer;            // ιδιοκτήτης (μέρος του κλειδιού)
    private String palletCode;            // εσωτερικός κωδικός (μέρος του κλειδιού)
    private PalletType palletType;        // Standard ή Half (Τ8)
    private boolean adr;                  // σημαία ADR (Τ10)
    private boolean fragile;              // σημαία Εύθραυστο (Τ10)
    private Receipt receipt;              // με ποια παραλαβή μπήκε
    private StoragePosition position;     // τρέχουσα θέση, null όταν δεν είναι στην αποθήκη

    public Pallet() {
    }

    public Pallet(Customer customer, String palletCode, PalletType palletType, boolean adr, boolean fragile) {
        setCustomer(customer);
        setPalletCode(palletCode);
        setPalletType(palletType);
        this.adr = adr;
        this.fragile = fragile;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = requireNonNull(customer, "Πελάτης παλέτας");
    }

    public String getPalletCode() {
        return palletCode;
    }

    public void setPalletCode(String palletCode) {
        this.palletCode = requireText(palletCode, "Κωδικός παλέτας", 30);
    }

    public PalletType getPalletType() {
        return palletType;
    }

    public void setPalletType(PalletType palletType) {
        this.palletType = requireNonNull(palletType, "Τύπος παλέτας");
    }

    public boolean isAdr() {
        return adr;
    }

    public void setAdr(boolean adr) {
        this.adr = adr;
    }

    public boolean isFragile() {
        return fragile;
    }

    public void setFragile(boolean fragile) {
        this.fragile = fragile;
    }

    public Receipt getReceipt() {
        return receipt;
    }

    public void setReceipt(Receipt receipt) {
        this.receipt = receipt;
    }

    public StoragePosition getPosition() {
        return position;
    }

    /**
     * Την καλεί μόνο η StoragePosition (assignPallet / release), ώστε οι δύο πλευρές
     * της σχέσης Παλέτα–Θέση να μένουν πάντα ίδιες.
     */
    void setPosition(StoragePosition position) {
        this.position = position;
    }

    /** Η παλέτα είναι μέσα στην αποθήκη όταν έχει θέση. */
    public boolean isInWarehouse() {
        return position != null;
    }

    /** Οι σημαίες ως κείμενο, π.χ. "ADR, Εύθραυστο" ή "-". */
    public String flagsText() {
        if (adr && fragile) {
            return "ADR, Εύθραυστο";
        }
        if (adr) {
            return "ADR";
        }
        return fragile ? "Εύθραυστο" : "-";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Pallet)) {
            return false;
        }
        Pallet other = (Pallet) o;
        return sameCustomer(customer, other.customer) && Objects.equals(palletCode, other.palletCode);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(palletCode);
    }

    // ίδιος πελάτης: το ίδιο αντικείμενο ή ίδιος αριθμητικός κωδικός
    private static boolean sameCustomer(Customer a, Customer b) {
        if (a == b) {
            return true;
        }
        return a != null && b != null && a.getCustomerCode() != null
                && a.getCustomerCode().equals(b.getCustomerCode());
    }

    @Override
    public String toString() {
        return customer.getCustomerCode() + "/" + palletCode + " " + palletType.getLabel()
                + " [" + flagsText() + "]"
                + (position == null ? "" : " θέση " + position.getCode());
    }
}
