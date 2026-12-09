package com.logicore.model;

public class TruckPosition {
    private String positionId;
    private Pallet pallet;
    private boolean reserved;

    public TruckPosition(String positionId) {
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

    public boolean isAvailable() {
        return pallet == null && !reserved;
    }

    public boolean assignPallet(Pallet pallet) {
        if (!isAvailable() || pallet == null) {
            return false;
        }
        this.pallet = pallet;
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
        this.pallet = null;
        this.reserved = false;
    }

    @Override
    public String toString() {
        return "Truck Position: " + positionId
                + " | Pallet: " + pallet
                + " | Reserved: " + reserved;
    }
}
