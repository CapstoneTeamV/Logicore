package com.logicore.model;

public class StoragePosition {

    // Μοναδικός κωδικός της θέσης αποθήκευσης
    private String positionId;

    // Παλέτα που βρίσκεται στη συγκεκριμένη θέση
    private Pallet pallet;

    // Δηλώνει αν η θέση έχει δεσμευτεί από κανονική παλέτα
    private boolean reserved;

    // Constructor για τη δημιουργία μιας θέσης αποθήκευσης
    public StoragePosition(String positionId) {
        this.positionId = positionId;
        this.pallet = null;
        this.reserved = false;
    }

    public String getPositionId() {
        return positionId;
    }

    public Pallet getPallet() {
        return pallet;
    }

    public boolean isReserved() {
        return reserved;
    }

    // Ελέγχει αν η θέση είναι διαθέσιμη
    public boolean isAvailable() {
        return pallet == null && !reserved;
    }

    // Τοποθετεί παλέτα στη συγκεκριμένη θέση
    public boolean assignPallet(Pallet pallet) {
        if (!isAvailable() || pallet == null) {
            return false;
        }
        this.pallet = pallet;
        return true;
    }

    // Δεσμεύει τη θέση ως δεύτερη θέση κανονικής παλέτας
    public boolean reservePosition() {
        if (!isAvailable()) {
            return false;
        }
        this.reserved = true;
        return true;
    }

    // Απελευθερώνει τη θέση
    public void clearPosition() {
        this.pallet = null;
        this.reserved = false;
    }

    @Override
    public String toString() {
        return "Storage Position: " + positionId
                + " | Pallet: " + pallet
                + " | Reserved: " + reserved;
    }
}
