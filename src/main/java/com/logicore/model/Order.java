package com.logicore.model;

import java.time.LocalDate;

/** Παραγγελία εξαγωγής πελάτη, αντιστοιχεί στον πίνακα l_orders. */
public class Order {

    /** Κατάσταση παραγγελίας, ίδια σειρά με τον πίνακα l_orderstatus (1..5). */
    public enum Status {
        IN_PROGRESS("Σε διεκπεραίωση"),
        CHECKED("Ελέγχθηκε"),
        TO_LOAD("Προς φόρτωση"),
        COMPLETED("Ολοκληρώθηκε"),
        CANCELLED("Ακυρώθηκε");

        private final String label;

        Status(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }

        /** Ο κωδικός της βάσης (O_Status_ID). */
        public int getDbId() {
            return ordinal() + 1;
        }
    }

    private Integer   orderId;      // null μέχρι να αποθηκευτεί
    private String    orderCode;
    private Customer  customer;
    private int       productId;    // θα γίνει Product όταν φτιαχτεί η κλάση
    private int       quantity;
    private LocalDate outputDate = LocalDate.now();
    private Status    status = Status.IN_PROGRESS;
    private Truck     truck;        // null μέχρι την ανάθεση
    private User      createdBy;

    public Order() {
    }

    public Order(String orderCode, Customer customer, int productId, int quantity, User createdBy) {
        if (orderCode == null || orderCode.isBlank()) {
            throw new IllegalArgumentException("Κωδικός παραγγελίας: είναι υποχρεωτικός");
        }
        if (customer == null || !customer.isActive()) {
            throw new IllegalArgumentException("Η παραγγελία χρειάζεται ενεργό πελάτη");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Η ποσότητα πρέπει να είναι μεγαλύτερη από 0");
        }
        this.orderCode = orderCode.trim();
        this.customer = customer;
        this.productId = productId;
        this.quantity = quantity;
        this.createdBy = createdBy;
    }

    /** Αλλαγή κατάστασης μόνο με τις επιτρεπτές μεταβάσεις. */
    public void changeStatus(Status next) {
        boolean ok = switch (status) {
            case IN_PROGRESS -> next == Status.CHECKED || next == Status.CANCELLED;
            case CHECKED     -> next == Status.TO_LOAD || next == Status.CANCELLED;
            case TO_LOAD     -> next == Status.COMPLETED;
            default          -> false;   // COMPLETED, CANCELLED: τελικές
        };
        if (!ok) {
            throw new IllegalStateException(orderCode + ": δεν επιτρέπεται "
                    + status.getLabel() + " -> " + next.getLabel());
        }
        this.status = next;
    }

    /** Ανάθεση φορτηγού: μόνο σε ελεγμένη παραγγελία, που περνά σε «Προς φόρτωση». */
    public void assignTruck(Truck t) {
        if (t == null || !t.isActive()) {
            throw new IllegalArgumentException("Χρειάζεται ενεργό φορτηγό");
        }
        if (status != Status.CHECKED) {
            throw new IllegalStateException(orderCode + ": πρέπει πρώτα να ελεγχθεί");
        }
        this.truck = t;
        changeStatus(Status.TO_LOAD);
    }

    public Integer getOrderId() {
        return orderId;
    }

    public void setOrderId(Integer orderId) {
        this.orderId = orderId;
    }

    public String getOrderCode() {
        return orderCode;
    }

    public Customer getCustomer() {
        return customer;
    }

    public int getProductId() {
        return productId;
    }

    public int getQuantity() {
        return quantity;
    }

    public LocalDate getOutputDate() {
        return outputDate;
    }

    public void setOutputDate(LocalDate outputDate) {
        this.outputDate = outputDate;
    }

    public Status getStatus() {
        return status;
    }

    public Truck getTruck() {
        return truck;
    }

    public User getCreatedBy() {
        return createdBy;
    }
}
