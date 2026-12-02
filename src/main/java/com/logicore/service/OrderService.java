package com.logicore.service;

import com.logicore.model.Customer;
import com.logicore.model.LOrder;
import com.logicore.model.Truck;
import com.logicore.model.User;
import java.util.ArrayList;

/**
 * Use cases παραγγελιών με τις κλάσεις της ομάδας όπως είναι (LOrder, Truck, Customer, User).
 * Τα δεδομένα κρατιούνται στη μνήμη σε ArrayList. Οι κανόνες μπαίνουν εδώ,
 * γιατί η LOrder δεν έχει δικούς της ελέγχους.
 */
public class OrderService {

    // Κωδικοί κατάστασης, ίδιοι με τον πίνακα l_orderstatus της βάσης.
    public static final int IN_PROGRESS = 1;   // Σε διεκπεραίωση
    public static final int CHECKED     = 2;   // Ελέγχθηκε
    public static final int TO_LOAD     = 3;   // Προς φόρτωση
    public static final int COMPLETED   = 4;   // Ολοκληρώθηκε
    public static final int CANCELLED   = 5;   // Ακυρώθηκε

    private static final String[] LABELS = {
        "", "Σε διεκπεραίωση", "Ελέγχθηκε", "Προς φόρτωση", "Ολοκληρώθηκε", "Ακυρώθηκε"
    };

    private final ArrayList<Customer> customers = new ArrayList<>();
    private final ArrayList<Truck>    trucks    = new ArrayList<>();
    private final ArrayList<LOrder>   orders    = new ArrayList<>();

    public static String label(int statusId) {
        return LABELS[statusId];
    }

    // --- αρχικά δεδομένα ---

    public void addCustomer(Customer c) {
        c.setCustomerId(customers.size() + 1);
        customers.add(c);
    }

    public void addTruck(Truck t) {
        t.setTruckId(trucks.size() + 1);
        trucks.add(t);
    }

    // --- use cases ---

    /** Καταχώριση νέας παραγγελίας. */
    public LOrder createOrder(String customerCode, int itemId, int quantity, User clerk) {
        Customer c = findCustomer(customerCode);
        if (c == null || !c.isActive()) {
            throw new IllegalArgumentException("Ο πελάτης " + customerCode + " δεν υπάρχει ή είναι ανενεργός");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Η ποσότητα πρέπει να είναι μεγαλύτερη από 0");
        }
        LOrder o = new LOrder();
        o.setOrdId(orders.size() + 1);
        o.setOrdCode("ORD-" + o.getOrdId());
        o.setOrdItemId(itemId);
        o.setOrdQuantity(quantity);
        o.setOrdStatusId(IN_PROGRESS);
        o.setOrdEmpId(clerk.getUserId() == null ? 0 : clerk.getUserId());
        orders.add(o);
        return o;
    }

    /** Ενημέρωση κατάστασης παραγγελίας, μόνο με τις επιτρεπτές μεταβάσεις. */
    public void changeStatus(String orderCode, int next) {
        LOrder o = findOrder(orderCode);
        int current = o.getOrdStatusId();
        boolean ok = (current == IN_PROGRESS && (next == CHECKED || next == CANCELLED))
                || (current == CHECKED && (next == TO_LOAD || next == CANCELLED))
                || (current == TO_LOAD && next == COMPLETED);
        if (!ok) {
            throw new IllegalStateException(orderCode + ": δεν επιτρέπεται "
                    + label(current) + " -> " + label(next));
        }
        o.setOrdStatusId(next);
    }

    /** Ανάθεση παραγγελίας σε φορτηγό: μόνο σε ελεγμένη, που περνά σε «Προς φόρτωση». */
    public void assignTruck(String orderCode, String plate) {
        LOrder o = findOrder(orderCode);
        Truck t = findTruck(plate);
        if (o.getOrdStatusId() != CHECKED) {
            throw new IllegalStateException(orderCode + ": πρέπει πρώτα να ελεγχθεί");
        }
        o.setOrdTruckId(t.getTruckId());
        changeStatus(orderCode, TO_LOAD);
    }

    /** Ακύρωση παραγγελίας. */
    public void cancelOrder(String orderCode) {
        changeStatus(orderCode, CANCELLED);
    }

    // --- αναζητήσεις ---

    public Customer findCustomer(String code) {
        for (Customer c : customers) {
            if (c.getCustomerCode().equals(code)) {
                return c;
            }
        }
        return null;
    }

    public Truck findTruck(String plate) {
        for (Truck t : trucks) {
            if (t.getPlate().equals(plate)) {
                return t;
            }
        }
        throw new IllegalArgumentException("Δεν υπάρχει φορτηγό " + plate);
    }

    public Truck findTruckById(int truckId) {
        for (Truck t : trucks) {
            if (t.getTruckId() == truckId) {
                return t;
            }
        }
        return null;
    }

    public LOrder findOrder(String code) {
        for (LOrder o : orders) {
            if (o.getOrdCode().equals(code)) {
                return o;
            }
        }
        throw new IllegalArgumentException("Δεν υπάρχει παραγγελία " + code);
    }
}
