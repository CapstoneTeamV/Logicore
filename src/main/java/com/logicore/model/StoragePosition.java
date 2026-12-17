package com.logicore.model;

import static com.logicore.util.Validation.requireNonNull;
import static com.logicore.util.Validation.requireText;

/**
 * Θέση αποθήκευσης: μία θέση για μία παλέτα, σε μία από τις 3 ζώνες (Τ12, Τ13).
 * Η θέση μένει δεσμευμένη όσο η παλέτα είναι στην αποθήκη και αποδεσμεύεται
 * με τη «Φορτώθηκε» (Τ14).
 *
 * <p>Η σχέση με την παλέτα είναι αμφίδρομη και αλλάζει μόνο από εδώ
 * ({@link #assignPallet} / {@link #release}), ώστε να μη χαλάει.
 */
public class StoragePosition {

    private Integer positionId;
    private String code;          // π.χ. ST-001
    private Zone zone;
    private Pallet pallet;        // null = ελεύθερη
    private boolean active = true;

    public StoragePosition() {
    }

    public StoragePosition(String code, Zone zone) {
        this.code = requireText(code, "Κωδικός θέσης", 20).toUpperCase();
        this.zone = requireNonNull(zone, "Ζώνη");
    }

    public Integer getPositionId() {
        return positionId;
    }

    public void setPositionId(Integer positionId) {
        this.positionId = positionId;
    }

    public String getCode() {
        return code;
    }

    public Zone getZone() {
        return zone;
    }

    public Pallet getPallet() {
        return pallet;
    }

    public boolean isActive() {
        return active;
    }

    public void deactivate() {
        this.active = false;
    }

    public void activate() {
        this.active = true;
    }

    /** Ελεύθερη = ενεργή και χωρίς παλέτα. */
    public boolean isAvailable() {
        return active && pallet == null;
    }

    /** Ταιριάζει η παλέτα σε αυτή τη θέση; ADR μόνο σε ζώνη ADR, οι άλλες στη ζώνη του τύπου τους (Τ13). */
    public boolean accepts(Pallet p) {
        return Zone.forPallet(p) == zone;
    }

    /** Τοποθετεί την παλέτα στη θέση και ενημερώνει και την παλέτα. */
    public void assignPallet(Pallet p) {
        requireNonNull(p, "Παλέτα");
        if (!isAvailable()) {
            throw new IllegalStateException("Η θέση " + code + " δεν είναι ελεύθερη");
        }
        if (!accepts(p)) {
            throw new IllegalStateException("Η παλέτα θέλει ζώνη " + Zone.forPallet(p).getLabel()
                    + ", η θέση " + code + " είναι στη ζώνη " + zone.getLabel());
        }
        if (p.getPosition() != null) {
            p.getPosition().release();
        }
        this.pallet = p;
        p.setPosition(this);
    }

    /** Αποδεσμεύει τη θέση (Τ14). */
    public void release() {
        if (pallet != null) {
            pallet.setPosition(null);
            pallet = null;
        }
    }

    @Override
    public String toString() {
        return code + " (" + zone.getLabel() + ")" + (pallet == null ? " ελεύθερη" : " → " + pallet.getPalletCode());
    }
}
