package com.logicore.model;

import java.time.LocalDateTime;

/** Κίνηση παλέτας (είσοδος, έξοδος, επιστροφή). */
public class PalletMovement {

    /** Είδος κίνησης. */
    public enum Kind {
        IN, OUT, RETURN
    }

    private Integer       movementId;   // null μέχρι να αποθηκευτεί
    private Pallet        pallet;
    private Kind          kind;
    private Order         order;        // null για είσοδο
    private User          user;
    private LocalDateTime movedAt = LocalDateTime.now();

    public PalletMovement() {
    }

    public PalletMovement(Pallet pallet, Kind kind, Order order, User user) {
        if (pallet == null || kind == null || user == null) {
            throw new IllegalArgumentException("Παλέτα, είδος και χρήστης είναι υποχρεωτικά");
        }
        if (kind == Kind.OUT && order == null) {
            throw new IllegalArgumentException("Η έξοδος χρειάζεται παραγγελία");
        }
        this.pallet = pallet;
        this.kind = kind;
        this.order = order;
        this.user = user;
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

    public Kind getKind() {
        return kind;
    }

    public Order getOrder() {
        return order;
    }

    public User getUser() {
        return user;
    }

    public LocalDateTime getMovedAt() {
        return movedAt;
    }
}
