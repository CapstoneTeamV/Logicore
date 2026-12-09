package com.logicore.model;

/**
 * Θέση αποθήκευσης — υποκλάση της LLocation (πίνακας l_location).
 * Το positionId αντιστοιχεί στον κωδικό θέσης locCode της LLocation.
 */
public class StoragePosition extends LLocation {
    private Pallet pallet;
    private boolean reserved;

    public StoragePosition() {
    }

    public StoragePosition(String positionId) {
        super(0, positionId, "EUR", null);
        this.pallet = null;
        this.reserved = false;
    }

    public StoragePosition(int locId, String positionId, String locUnitType, String locType) {
        super(locId, positionId, locUnitType, locType);
        this.pallet = null;
        this.reserved = false;
    }

    // --- Σύνδεση με το locCode της LLocation ---

    public String getPositionId() {
        return getLocCode();
    }

    public void setPositionId(String positionId) {
        setLocCode(positionId);
    }

    // --- Διαχείριση παλέτας & δέσμευσης ---

    public Pallet getPallet() {
        return pallet;
    }

    public boolean isReserved() {
        return reserved;
    }

    public boolean isAvailable() {
        return pallet == null && !reserved;
    }

    public boolean assignPallet(Pallet pallet) {
        if (!isAvailable() || pallet == null) {
            return false;
        }
        this.pallet = pallet;
        pallet.setLocation(this); // ενημερώνει αυτόματα το LLocation του LItem/Pallet
        return true;
    }

    public boolean reservePosition() {
        if (!isAvailable()) {
            return false;
        }
        this.reserved = true;
        return true;
    }

    public void clearPosition() {
        if (this.pallet != null) {
            this.pallet.setLocation(null);
        }
        this.pallet = null;
        this.reserved = false;
    }

    @Override
    public String toString() {
        return "Storage Position: " + getPositionId()
                + " | Pallet: " + pallet
                + " | Reserved: " + reserved;
    }
}