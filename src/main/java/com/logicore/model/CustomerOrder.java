package com.logicore.model;

import static com.logicore.util.Validation.requireDigits;
import static com.logicore.util.Validation.requireNonNull;
import static com.logicore.util.Validation.requireText;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Παραγγελία μεταφοράς παλετών του ίδιου πελάτη (Τ15–Τ18). Αντικαθιστά την παλιά LOrder:
 * αντί για ids (ordTruckId, ordEmpId, ordStatusId...) κρατά τα ίδια τα αντικείμενα.
 *
 * <p>Παραδίδεται ατόφια, με ένα φορτηγό (Τ4, Τ20). Οι επιχειρησιακοί κανόνες
 * (ποιος ρόλος, θέσεις, κινήσεις) είναι στο {@code OrderService}. Εδώ μένουν
 * οι κανόνες που αφορούν μόνο την ίδια την παραγγελία.
 */
public class CustomerOrder {

    private Integer orderId;
    private String orderCode;
    private Customer customer;
    private String postalCode;          // ΤΚ, 5 ψηφία (Τ15)
    private String addressText;         // διεύθυνση παράδοσης ως κείμενο (Τ15)
    private LocalDate onDemandDate;     // η μόνη ημερομηνία της παραγγελίας (Τ16)
    private OrderStatus status = OrderStatus.REGISTERED;
    private Truck truck;                // null μέχρι να ανατεθεί
    private User createdBy;
    private LocalDateTime createdAt;
    private final List<Pallet> pallets = new ArrayList<>();
    private final List<OrderStatusHistory> history = new ArrayList<>();

    public CustomerOrder() {
    }

    public CustomerOrder(String orderCode, Customer customer, String postalCode, String addressText,
                         LocalDate onDemandDate, User createdBy) {
        this.orderCode = requireText(orderCode, "Κωδικός παραγγελίας", 20);
        this.customer = requireNonNull(customer, "Πελάτης");
        this.postalCode = requireDigits(postalCode, "ΤΚ", 5);
        this.addressText = requireText(addressText, "Διεύθυνση", 255);
        this.onDemandDate = requireNonNull(onDemandDate, "Ημερομηνία On Demand");
        this.createdBy = requireNonNull(createdBy, "Χρήστης");
        this.createdAt = LocalDateTime.now();
        history.add(new OrderStatusHistory(this, null, OrderStatus.REGISTERED, createdBy));
    }

    /** Δεσμεύει παλέτα στην παραγγελία. Πρέπει να είναι του ίδιου πελάτη (Τ17). */
    /**
     * Παραγγελία όπως είναι αποθηκευμένη στη βάση (για τον DAO). Το ιστορικό ξεκινά άδειο
     * και γεμίζει με {@link #restoreHistory(OrderStatusHistory)}.
     */
    public static CustomerOrder restore(Integer id, String code, Customer customer, String postalCode,
                                        String addressText, LocalDate onDemandDate, User createdBy,
                                        LocalDateTime createdAt) {
        CustomerOrder o = new CustomerOrder(code, customer, postalCode, addressText, onDemandDate, createdBy);
        o.orderId = id;
        o.createdAt = requireNonNull(createdAt, "Χρόνος καταχώρισης");
        o.history.clear();
        return o;
    }

    /** Τρέχουσα κατάσταση και φορτηγό από τη βάση (για τον DAO). */
    public void restoreState(OrderStatus loadedStatus, Truck loadedTruck) {
        this.status = requireNonNull(loadedStatus, "Κατάσταση παραγγελίας");
        this.truck = loadedTruck;
    }

    /** Μία εγγραφή ιστορικού από τη βάση, με τη σειρά που γράφτηκαν (για τον DAO). */
    public void restoreHistory(OrderStatusHistory entry) {
        if (entry.getOrder() != this) {
            throw new IllegalArgumentException("Το ιστορικό ανήκει σε άλλη παραγγελία");
        }
        history.add(entry);
    }

    public void addPallet(Pallet pallet) {
        requireNonNull(pallet, "Παλέτα");
        if (!pallet.getCustomer().equals(customer)) {
            throw new IllegalArgumentException("Η παλέτα " + pallet.getPalletCode() + " ανήκει σε άλλον πελάτη");
        }
        if (pallets.contains(pallet)) {
            throw new IllegalArgumentException("Η παλέτα " + pallet.getPalletCode() + " είναι ήδη στην παραγγελία");
        }
        pallets.add(pallet);
    }

    /**
     * Αλλάζει κατάσταση αν η μετάβαση επιτρέπεται και τη γράφει στο ιστορικό (Τ24).
     *
     * @throws IllegalStateException αν η μετάβαση δεν επιτρέπεται
     */
    public void changeStatus(OrderStatus next, User by) {
        if (!status.canMoveTo(next)) {
            throw new IllegalStateException(orderCode + ": δεν επιτρέπεται " + status.getLabel()
                    + " → " + next.getLabel());
        }
        history.add(new OrderStatusHistory(this, status, next, by));
        status = next;
    }

    /** Σύνολο θέσεων σε ισοδύναμα standard (για τη χωρητικότητα του φορτηγού, Τ9). */
    public double totalEquivalent() {
        double sum = 0;
        for (Pallet p : pallets) {
            sum += p.getPalletType().getEquivalent();
        }
        return sum;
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

    public String getPostalCode() {
        return postalCode;
    }

    public String getAddressText() {
        return addressText;
    }

    public LocalDate getOnDemandDate() {
        return onDemandDate;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public Truck getTruck() {
        return truck;
    }

    public void setTruck(Truck truck) {
        this.truck = truck;
    }

    public User getCreatedBy() {
        return createdBy;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public List<Pallet> getPallets() {
        return Collections.unmodifiableList(pallets);
    }

    public List<OrderStatusHistory> getHistory() {
        return Collections.unmodifiableList(history);
    }

    @Override
    public String toString() {
        return orderCode + " " + customer.getCustomerCode() + " ΤΚ " + postalCode + " " + status.getLabel()
                + " (" + pallets.size() + " παλέτες" + (truck == null ? "" : ", φορτηγό " + truck.getPlate()) + ")";
    }
}
