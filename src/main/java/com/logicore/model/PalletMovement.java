package com.logicore.model;

import static com.logicore.util.Validation.requireNonNull;

import java.time.LocalDateTime;

/**
 * Κίνηση παλέτας: κάθε φυσική είσοδος, έξοδος ή επιστροφή με timestamp (Τ24).
 * Από τις κινήσεις υπολογίζονται οι παλετοημέρες (Τ25, Τ26).
 * Αντικαθιστά την MovementPalletFinal, όπου οι αναφορές ήταν σε σχόλια.
 */
public class PalletMovement {

    private Integer movementId;
    private Pallet pallet;
    private MovementKind kind;
    private LocalDateTime movedAt;
    private CustomerOrder order;     // για OUT και RETURN, null για IN
    private Receipt receipt;         // για IN, null αλλιώς
    private User user;

    public PalletMovement() {
    }

    public PalletMovement(Pallet pallet, MovementKind kind, LocalDateTime movedAt, User user) {
        this.pallet = requireNonNull(pallet, "Παλέτα");
        this.kind = requireNonNull(kind, "Είδος κίνησης");
        this.movedAt = requireNonNull(movedAt, "Χρόνος κίνησης");
        this.user = requireNonNull(user, "Χρήστης");
    }

    public Integer getMovementId() {
        return movementId;
    }

    public void setMovementId(Integer movementId) {
        this.movementId = movementId;
    }

    public Pallet getPallet() {
        return pallet;
    }

    public MovementKind getKind() {
        return kind;
    }

    public LocalDateTime getMovedAt() {
        return movedAt;
    }

    public CustomerOrder getOrder() {
        return order;
    }

    public void setOrder(CustomerOrder order) {
        this.order = order;
    }

    public Receipt getReceipt() {
        return receipt;
    }

    public void setReceipt(Receipt receipt) {
        this.receipt = receipt;
    }

    public User getUser() {
        return user;
    }

    @Override
    public String toString() {
        return movedAt.withNano(0) + "  " + kind.getLabel() + "  " + pallet.getCustomer().getCustomerCode()
                + "/" + pallet.getPalletCode()
                + (order == null ? "" : "  παραγγελία " + order.getOrderCode())
                + (receipt == null ? "" : "  παραλαβή " + receipt.getReceiptCode());
    }
}
