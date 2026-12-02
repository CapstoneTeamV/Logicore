package com.logicore;

import com.logicore.model.Customer;
import com.logicore.model.Order;
import com.logicore.model.Truck;
import com.logicore.model.User;
import java.util.ArrayList;
import java.util.List;

/**
 * Demo της εφαρμογής LogiCore 3PL.
 * Τρία use cases με δεδομένα στη μνήμη, χωρίς μενού και χωρίς βάση:
 * καταχώριση παραγγελίας, ενημέρωση κατάστασης, ανάθεση σε φορτηγό.
 *
 * <p>Οι ArrayList βρίσκονται μέσα σε αυτή την κλάση, χωρίς χωριστό service.
 * Οι κανόνες της παραγγελίας (ποσότητα, μεταβάσεις, ανάθεση) είναι μέσα στην κλάση Order.
 */
public final class Main {

    // =============================================================
    // Δεδομένα: οι λίστες στη θέση της βάσης
    // =============================================================

    private static final List<Customer> CUSTOMERS = new ArrayList<>();
    private static final List<Truck>    TRUCKS    = new ArrayList<>();
    private static final List<Order>    ORDERS    = new ArrayList<>();

    // Ιδιωτικός constructor: η Main έχει μόνο static μεθόδους.
    private Main() {
    }

    /** Το σενάριο του demo: η παραγγελία ORD-1 περνά από όλες τις φάσεις της. */
    public static void main(String[] args) {
        System.out.println("=== LogiCore 3PL - Demo παραγγελιών ===");

        // Κάθε εκτέλεση ξεκινά με άδειες λίστες.
        reset();

        // ---------------------------------------------------------
        // Βήμα 1: Αρχικά δεδομένα
        // ---------------------------------------------------------
        System.out.println("\n[1] Αρχικά δεδομένα");

        addCustomer(new Customer("HOMEMARKT", "Home Markt ΑΕ", "094000001"));
        addTruck(new Truck("ΙΚΥ-1234", Truck.Type.LARGE));
        User clerk = new User("mpapadopoulou", "Μαρία Παπαδοπούλου", "1234", User.Role.CLERK);

        System.out.println("Πελάτης: HOMEMARKT");
        System.out.println("Φορτηγό: ΙΚΥ-1234");
        System.out.println("Χρήστης: " + clerk.getFullName() + " (" + clerk.getRole().getLabel() + ")");

        // ---------------------------------------------------------
        // Βήμα 2: Use case "Καταχώριση νέας παραγγελίας"
        // ---------------------------------------------------------
        System.out.println("\n[2] Καταχώριση νέας παραγγελίας");

        Order order = createOrder("HOMEMARKT", 10, 12, clerk);
        System.out.println("Νέα παραγγελία " + order.getOrderCode()
                + ", κατάσταση: " + order.getStatus().getLabel());

        // Λάθος περίπτωση: ποσότητα 0. Την απορρίπτει ο constructor της Order.
        try {
            createOrder("HOMEMARKT", 10, 0, clerk);
        } catch (IllegalArgumentException e) {
            System.out.println("Απορρίφθηκε: " + e.getMessage());
        }

        // ---------------------------------------------------------
        // Βήμα 3: Use case "Ενημέρωση κατάστασης παραγγελίας"
        // ---------------------------------------------------------
        System.out.println("\n[3] Ενημέρωση κατάστασης");

        changeStatus("ORD-1", Order.Status.CHECKED);
        System.out.println("ORD-1 -> " + order.getStatus().getLabel());

        // ---------------------------------------------------------
        // Βήμα 4: Use case "Ανάθεση παραγγελίας σε φορτηγό"
        // ---------------------------------------------------------
        System.out.println("\n[4] Ανάθεση σε φορτηγό");

        assignTruck("ORD-1", "ΙΚΥ-1234");
        // Η Order κρατά το ίδιο το αντικείμενο Truck, οπότε η πινακίδα διαβάζεται απευθείας.
        System.out.println("ORD-1 -> φορτηγό " + order.getTruck().getPlate()
                + ", κατάσταση: " + order.getStatus().getLabel());

        // ---------------------------------------------------------
        // Βήμα 5: Ολοκλήρωση και μη επιτρεπτή αλλαγή
        // ---------------------------------------------------------
        System.out.println("\n[5] Ολοκλήρωση");

        changeStatus("ORD-1", Order.Status.COMPLETED);
        System.out.println("ORD-1 -> " + order.getStatus().getLabel());

        // Λάθος περίπτωση: μια ολοκληρωμένη παραγγελία δεν ακυρώνεται.
        try {
            cancelOrder("ORD-1");
        } catch (IllegalStateException e) {
            System.out.println("Απορρίφθηκε: " + e.getMessage());
        }

        System.out.println("\n=== Τέλος demo ===");
    }

    // =============================================================
    // Αρχικά δεδομένα
    // =============================================================

    /** Αδειάζει τις λίστες (στην αρχή της main() και πριν από κάθε test). */
    static void reset() {
        CUSTOMERS.clear();
        TRUCKS.clear();
        ORDERS.clear();
    }

    /** Προσθέτει πελάτη. Δεν δέχεται δεύτερο πελάτη με τον ίδιο κωδικό. */
    static void addCustomer(Customer c) {
        if (findCustomer(c.getCustomerCode()) != null) {
            throw new IllegalArgumentException("Υπάρχει ήδη πελάτης " + c.getCustomerCode());
        }
        c.setCustomerId(CUSTOMERS.size() + 1);
        CUSTOMERS.add(c);
    }

    /** Προσθέτει φορτηγό. Δεν δέχεται δεύτερο φορτηγό με την ίδια πινακίδα. */
    static void addTruck(Truck t) {
        if (findTruck(t.getPlate()) != null) {
            throw new IllegalArgumentException("Υπάρχει ήδη φορτηγό " + t.getPlate());
        }
        t.setTruckId(TRUCKS.size() + 1);
        TRUCKS.add(t);
    }

    // =============================================================
    // Use cases
    // =============================================================

    /**
     * Use case «Καταχώριση νέας παραγγελίας». Ο κωδικός δίνεται αυτόματα (ORD-1, ORD-2, ...).
     * Τους ελέγχους ποσότητας και ενεργού πελάτη τους κάνει και ο constructor της Order.
     */
    static Order createOrder(String customerCode, int productId, int quantity, User createdBy) {
        Customer c = findCustomer(customerCode);
        if (c == null) {
            throw new IllegalArgumentException("Δεν υπάρχει πελάτης " + customerCode);
        }
        if (!c.isActive()) {
            throw new IllegalArgumentException("Ο πελάτης " + customerCode + " είναι ανενεργός");
        }
        int id = ORDERS.size() + 1;
        Order o = new Order("ORD-" + id, c, productId, quantity, createdBy);
        o.setOrderId(id);
        ORDERS.add(o);
        return o;
    }

    /** Use case «Ενημέρωση κατάστασης». Τις επιτρεπτές μεταβάσεις τις ελέγχει η Order. */
    static void changeStatus(String orderCode, Order.Status next) {
        requireOrder(orderCode).changeStatus(next);
    }

    /** Use case «Ανάθεση σε φορτηγό». Η Order δέχεται μόνο ενεργό φορτηγό και μόνο αν έχει ελεγχθεί. */
    static void assignTruck(String orderCode, String plate) {
        Truck t = findTruck(plate);
        if (t == null) {
            throw new IllegalArgumentException("Δεν υπάρχει φορτηγό " + plate);
        }
        requireOrder(orderCode).assignTruck(t);
    }

    /** Ακύρωση: αλλαγή κατάστασης σε CANCELLED, με τους ίδιους κανόνες. */
    static void cancelOrder(String orderCode) {
        requireOrder(orderCode).changeStatus(Order.Status.CANCELLED);
    }

    // =============================================================
    // Αναζητήσεις στις λίστες
    // =============================================================

    /** Βρίσκει πελάτη με τον κωδικό του (χωρίς διάκριση κεφαλαίων). null αν δεν υπάρχει. */
    static Customer findCustomer(String code) {
        for (Customer c : CUSTOMERS) {
            if (c.getCustomerCode().equalsIgnoreCase(code)) {
                return c;
            }
        }
        return null;
    }

    /** Βρίσκει φορτηγό με την πινακίδα του. null αν δεν υπάρχει. */
    static Truck findTruck(String plate) {
        for (Truck t : TRUCKS) {
            if (t.getPlate().equalsIgnoreCase(plate)) {
                return t;
            }
        }
        return null;
    }

    /** Βρίσκει παραγγελία με τον κωδικό της. null αν δεν υπάρχει. */
    static Order findOrder(String code) {
        for (Order o : ORDERS) {
            if (o.getOrderCode().equalsIgnoreCase(code)) {
                return o;
            }
        }
        return null;
    }

    /** Όλες οι παραγγελίες μιας κατάστασης. */
    static List<Order> findByStatus(Order.Status status) {
        List<Order> result = new ArrayList<>();
        for (Order o : ORDERS) {
            if (o.getStatus() == status) {
                result.add(o);
            }
        }
        return result;
    }

    /** Πόσες παραγγελίες υπάρχουν στη λίστα. */
    static int orderCount() {
        return ORDERS.size();
    }

    /** Όπως η findOrder, αλλά αν δεν βρει πετά exception. Τη χρησιμοποιούν τα use cases. */
    private static Order requireOrder(String code) {
        Order o = findOrder(code);
        if (o == null) {
            throw new IllegalArgumentException("Δεν υπάρχει παραγγελία " + code);
        }
        return o;
    }
}
