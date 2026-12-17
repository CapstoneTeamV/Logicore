package com.logicore.model;

import java.time.LocalDateTime;

/**
 * Μία γραμμή στο ιστορικό της παραγγελίας: κάθε αλλαγή κατάστασης με timestamp
 * και τον χρήστη που την έκανε (Τ24). Εδώ φαίνονται και οι επαναδρομολογήσεις (Τ22).
 */
public class OrderStatusHistory {

    private final CustomerOrder order;
    private final OrderStatus fromStatus;     // null στην καταχώριση
    private final OrderStatus toStatus;
    private final User changedBy;
    private final LocalDateTime changedAt;

    public OrderStatusHistory(CustomerOrder order, OrderStatus fromStatus, OrderStatus toStatus, User changedBy) {
        this.order = order;
        this.fromStatus = fromStatus;
        this.toStatus = toStatus;
        this.changedBy = changedBy;
        this.changedAt = LocalDateTime.now();
    }

    /** Εγγραφή από τη βάση, με τον χρόνο που είχε αποθηκευτεί (για τον DAO). */
    public OrderStatusHistory(CustomerOrder order, OrderStatus fromStatus, OrderStatus toStatus, User changedBy,
                              LocalDateTime changedAt) {
        this.order = order;
        this.fromStatus = fromStatus;
        this.toStatus = toStatus;
        this.changedBy = changedBy;
        this.changedAt = changedAt;
    }

    public CustomerOrder getOrder() {
        return order;
    }

    public OrderStatus getFromStatus() {
        return fromStatus;
    }

    public OrderStatus getToStatus() {
        return toStatus;
    }

    public User getChangedBy() {
        return changedBy;
    }

    public LocalDateTime getChangedAt() {
        return changedAt;
    }

    @Override
    public String toString() {
        return changedAt.withNano(0) + "  " + (fromStatus == null ? "-" : fromStatus.getLabel())
                + " → " + toStatus.getLabel() + "  (" + changedBy.getUsername() + ")";
    }
}
