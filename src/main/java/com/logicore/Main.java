package com.logicore;

import com.logicore.model.Customer;
import com.logicore.model.LOrder;
import com.logicore.model.Truck;
import com.logicore.model.User;
import java.util.ArrayList;

/**
 * Demo της εφαρμογής LogiCore 3PL με τις κλάσεις της ομάδας όπως είναι στη main.
 * Τρία use cases με δεδομένα στη μνήμη. Οι ArrayList και οι κανόνες βρίσκονται
 * μέσα σε αυτή την κλάση, χωρίς χωριστό service, μενού ή βάση.
 */
public final class Main {

    // Κωδικοί κατάστασης, ίδιοι με τον πίνακα l_orderstatus της βάσης.
    static final int IN_PROGRESS = 1;   // Σε διεκπεραίωση
    static final int CHECKED     = 2;   // Ελέγχθηκε
    static final int TO_LOAD     = 3;   // Προς φόρτωση
    static final int COMPLETED   = 4;   // Ολοκληρώθηκε
    static final int CANCELLED   = 5;   // Ακυρώθηκε

    private static final String[] LABELS = {
        "", "Σε διεκπεραίωση", "Ελέγχθηκε", "Προς φόρτωση", "Ολοκληρώθηκε", "Ακυρώθηκε"
    };

    // Τα δεδομένα του demo, μόνο στη μνήμη.
    private static final ArrayList<Customer> CUSTOMERS = new ArrayList<>();
    private static final ArrayList<Truck>    TRUCKS    = new ArrayList<>();
    private static final ArrayList<LOrder>   ORDERS    = new ArrayList<>();

    private Main() {
    }

    public static void main(String[] args) {
        System.out.println("=== LogiCore 3PL - Demo παραγγελιών ===");

        // Κάθε εκτέλεση ξεκινά με άδειες λίστες.
        CUSTOMERS.clear();
        TRUCKS.clear();
        ORDERS.clear();

        // ---------------------------------------------------------
        // Βήμα 1: Αρχικά δεδομένα
        // ---------------------------------------------------------
        System.out.println("\n[1] Αρχικά δεδομένα");

        addCustomer(new Customer("HOMEMARKT", "Home Markt ΑΕ", "094000001"));
        addTruck(new Truck("ΙΚΥ-1234", "LARGE", 33));
        User clerk = new User("mpapadopoulou", "Μαρία Παπαδοπούλου", "1234", User.Role.CLERK);
        clerk.setUserId(1);

        System.out.println("Πελάτης: HOMEMARKT");
        System.out.println("Φορτηγό: ΙΚΥ-1234");
        System.out.println("Χρήστης: " + clerk.getFullName() + " (" + clerk.getRole().getLabel() + ")");

        // ---------------------------------------------------------
        // Βήμα 2: Use case "Καταχώριση νέας παραγγελίας"
        // ---------------------------------------------------------
        System.out.println("\n[2] Καταχώριση νέας παραγγελίας");

        LOrder order = createOrder("HOMEMARKT", 10, 12, clerk);
        System.out.println("Νέα παραγγελία " + order.getOrdCode()
                + ", κατάσταση: " + label(order.getOrdStatusId()));

        // Λάθος περίπτωση: ποσότητα 0. Το σύστημα την απορρίπτει.
        try {
            createOrder("HOMEMARKT", 10, 0, clerk);
        } catch (IllegalArgumentException e) {
            System.out.println("Απορρίφθηκε: " + e.getMessage());
        }

        // ---------------------------------------------------------
        // Βήμα 3: Use case "Ενημέρωση κατάστασης παραγγελίας"
        // ---------------------------------------------------------
        System.out.println("\n[3] Ενημέρωση κατάστασης");

        changeStatus("ORD-1", CHECKED);
        System.out.println("ORD-1 -> " + label(order.getOrdStatusId()));

        // ---------------------------------------------------------
        // Βήμα 4: Use case "Ανάθεση παραγγελίας σε φορτηγό"
        // ---------------------------------------------------------
        System.out.println("\n[4] Ανάθεση σε φορτηγό");

        assignTruck("ORD-1", "ΙΚΥ-1234");
        Truck truck = findTruckById(order.getOrdTruckId());
        System.out.println("ORD-1 -> φορτηγό " + truck.getPlate()
                + ", κατάσταση: " + label(order.getOrdStatusId()));

        // ---------------------------------------------------------
        // Βήμα 5: Ολοκλήρωση και μη επιτρεπτή αλλαγή
        // ---------------------------------------------------------
        System.out.println("\n[5] Ολοκλήρωση");

        changeStatus("ORD-1", COMPLETED);
        System.out.println("ORD-1 -> " + label(order.getOrdStatusId()));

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

    static void addCustomer(Customer c) {
        c.setCustomerId(CUSTOMERS.size() + 1);
        CUSTOMERS.add(c);
    }

    static void addTruck(Truck t) {
        t.setTruckId(TRUCKS.size() + 1);
        TRUCKS.add(t);
    }

    // =============================================================
    // Use cases
    // =============================================================

    /** Καταχώριση νέας παραγγελίας. */
    static LOrder createOrder(String customerCode, int itemId, int quantity, User clerk) {
        Customer c = findCustomer(customerCode);
        if (c == null || !c.isActive()) {
            throw new IllegalArgumentException("Ο πελάτης " + customerCode + " δεν υπάρχει ή είναι ανενεργός");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Η ποσότητα πρέπει να είναι μεγαλύτερη από 0");
        }
        LOrder o = new LOrder();
        o.setOrdId(ORDERS.size() + 1);
        o.setOrdCode("ORD-" + o.getOrdId());
        o.setOrdItemId(itemId);
        o.setOrdQuantity(quantity);
        o.setOrdStatusId(IN_PROGRESS);
        o.setOrdEmpId(clerk.getUserId() == null ? 0 : clerk.getUserId());
        ORDERS.add(o);
        return o;
    }

    /** Ενημέρωση κατάστασης παραγγελίας, μόνο με τις επιτρεπτές μεταβάσεις. */
    static void changeStatus(String orderCode, int next) {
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
    static void assignTruck(String orderCode, String plate) {
        LOrder o = findOrder(orderCode);
        Truck t = findTruck(plate);
        if (o.getOrdStatusId() != CHECKED) {
            throw new IllegalStateException(orderCode + ": πρέπει πρώτα να ελεγχθεί");
        }
        o.setOrdTruckId(t.getTruckId());
        changeStatus(orderCode, TO_LOAD);
    }

    /** Ακύρωση παραγγελίας. */
    static void cancelOrder(String orderCode) {
        changeStatus(orderCode, CANCELLED);
    }

    // =============================================================
    // Αναζητήσεις στις λίστες
    // =============================================================

    static String label(int statusId) {
        return LABELS[statusId];
    }

    static Customer findCustomer(String code) {
        for (Customer c : CUSTOMERS) {
            if (c.getCustomerCode().equals(code)) {
                return c;
            }
        }
        return null;
    }

    static Truck findTruck(String plate) {
        for (Truck t : TRUCKS) {
            if (t.getPlate().equals(plate)) {
                return t;
            }
        }
        throw new IllegalArgumentException("Δεν υπάρχει φορτηγό " + plate);
    }

    static Truck findTruckById(int truckId) {
        for (Truck t : TRUCKS) {
            if (t.getTruckId() == truckId) {
                return t;
            }
        }
        return null;
    }

    static LOrder findOrder(String code) {
        for (LOrder o : ORDERS) {
            if (o.getOrdCode().equals(code)) {
                return o;
            }
        }
        throw new IllegalArgumentException("Δεν υπάρχει παραγγελία " + code);
    }
}
