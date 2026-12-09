package com.logicore.model;

import java.time.LocalDateTime;

public class MovementPalletFinal {
    private int movementId;
    private Pallet pallet;
    private MovementKind kind;
    private LocalDateTime movedAt;
    private LOrder order;
    private LEmployee employee;

    public MovementPalletFinal() {
    }

    public MovementPalletFinal(int movementId, Pallet pallet, MovementKind kind,
                               LOrder order, LEmployee employee) {
        this.movementId = movementId;
        this.pallet = pallet;
        this.kind = kind;
        this.movedAt = LocalDateTime.now();
        this.order = order;
        this.employee = employee;
    }

    public int getMovementId() {
        return movementId;
    }

    public void setMovementId(int movementId) {
        this.movementId = movementId;
    }

    public Pallet getPallet() {
        return pallet;
    }

    public void setPallet(Pallet pallet) {
        this.pallet = pallet;
    }

    public MovementKind getKind() {
        return kind;
    }

    public void setKind(MovementKind kind) {
        this.kind = kind;
    }

    public LocalDateTime getMovedAt() {
        return movedAt;
    }

    public void setMovedAt(LocalDateTime movedAt) {
        this.movedAt = movedAt;
    }

    public LOrder getOrder() {
        return order;
    }

    public void setOrder(LOrder order) {
        this.order = order;
    }

    public LEmployee getEmployee() {
        return employee;
    }

    public void setEmployee(LEmployee employee) {
        this.employee = employee;
    }
}
