package com.logicore;

import com.logicore.model.Customer;
import com.logicore.model.LOrder;
import com.logicore.model.Truck;
import com.logicore.model.User;
import java.util.ArrayList;

/**
 * Demo της εφαρμογής LogiCore 3PL με τις κλάσεις της ομάδας όπως είναι στη main.
 * Πέντε use cases με δεδομένα στη μνήμη. Οι ArrayList και οι κανόνες βρίσκονται
 * μέσα σε αυτή την κλάση, χωρίς χωριστό service, μενού ή βάση.
 *
 * <p>Η κλάση έχει τρία μέρη:
 * <ol>
 *   <li>Τα δεδομένα: κωδικοί κατάστασης και τρεις ArrayList (πελάτες, φορτηγά, παραγγελίες).</li>
 *   <li>Η main(): το σενάριο σε 7 βήματα, που τυπώνει τι γίνεται σε κάθε βήμα.</li>
 *   <li>Οι static μέθοδοι: τα use cases (createOrder, changeStatus, assignTruck, cancelOrder, printOrders)
 *       και οι αναζητήσεις στις λίστες.</li>
 * </ol>
 *
 * <p>Κλάσεις της ομάδας που χρησιμοποιούνται: Customer, User, Truck, LOrder (χωρίς αλλαγές στον κώδικά τους).
 */
public final class Main {

    // =============================================================
    // Δεδομένα
    // =============================================================

    // Κωδικοί κατάστασης, ίδιοι με τον πίνακα l_orderstatus της βάσης.
    // Η LOrder κρατά την κατάσταση ως int (ordStatusId), γι' αυτό χρειάζονται σταθερές.
    static final int IN_PROGRESS = 1;   // Σε διεκπεραίωση
    static final int CHECKED     = 2;   // Ελέγχθηκε
    static final int TO_LOAD     = 3;   // Προς φόρτωση
    static final int COMPLETED   = 4;   // Ολοκληρώθηκε
    static final int CANCELLED   = 5;   // Ακυρώθηκε

    // Το κείμενο κάθε κατάστασης για την εκτύπωση. Η θέση 0 μένει κενή,
    // ώστε LABELS[1] = «Σε διεκπεραίωση», LABELS[2] = «Ελέγχθηκε» κ.ο.κ.
    private static final String[] LABELS = {
        "", "Σε διεκπεραίωση", "Ελέγχθηκε", "Προς φόρτωση", "Ολοκληρώθηκε", "Ακυρώθηκε"
    };

    // Τα δεδομένα του demo, μόνο στη μνήμη (στη θέση της βάσης).
    // private: μόνο οι μέθοδοι αυτής της κλάσης τα αλλάζουν.
    private static final ArrayList<Customer> CUSTOMERS = new ArrayList<>();
    private static final ArrayList<Truck>    TRUCKS    = new ArrayList<>();
    private static final ArrayList<LOrder>   ORDERS    = new ArrayList<>();

    // Ιδιωτικός constructor: η Main δεν φτιάχνει αντικείμενα, έχει μόνο static μεθόδους.
    private Main() {
    }

    /**
     * Το σενάριο του demo: μία παραγγελία (ORD-1) περνά από όλες τις φάσεις της.
     * Δεν διαβάζει τίποτα από τον χρήστη, μόνο τυπώνει τα αποτελέσματα.
     *
     * @param args δεν χρησιμοποιούνται
     */
    public static void main(String[] args) {
        System.out.println("=== LogiCore 3PL - Demo παραγγελιών ===");

        // Κάθε εκτέλεση ξεκινά με άδειες λίστες (σημαντικό όταν το MainTest την τρέχει ξανά).
        CUSTOMERS.clear();
        TRUCKS.clear();
        ORDERS.clear();

        // ---------------------------------------------------------
        // Βήμα 1: Αρχικά δεδομένα
        // ---------------------------------------------------------
        System.out.println("\n[1] Αρχικά δεδομένα");

        // Ένας πελάτης, ένα φορτηγό και ο υπάλληλος που κάνει τις καταχωρίσεις.
        addCustomer(new Customer("HOMEMARKT", "Home Markt ΑΕ", "094000001"));
        addTruck(new Truck("ΙΚΥ-1234", "LARGE", 33));
        User clerk = new User("mpapadopoulou", "Μαρία Παπαδοπούλου", "1234", User.Role.CLERK);
        clerk.setUserId(1);   // το id που θα γραφτεί στην παραγγελία ως ordEmpId

        System.out.println("Πελάτης: HOMEMARKT");
        System.out.println("Φορτηγό: ΙΚΥ-1234");
        System.out.println("Χρήστης: " + clerk.getFullName() + " (" + clerk.getRole().getLabel() + ")");

        // ---------------------------------------------------------
        // Βήμα 2: Use case "Καταχώριση νέας παραγγελίας"
        // ---------------------------------------------------------
        System.out.println("\n[2] Καταχώριση νέας παραγγελίας");

        // Παραγγελία 12 τεμαχίων του προϊόντος 10 για τον HOMEMARKT. Ξεκινά σε «Σε διεκπεραίωση».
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

        // Ο υπάλληλος έλεγξε την παραγγελία: 1 -> 2.
        changeStatus("ORD-1", CHECKED);
        System.out.println("ORD-1 -> " + label(order.getOrdStatusId()));

        // ---------------------------------------------------------
        // Βήμα 4: Use case "Ανάθεση παραγγελίας σε φορτηγό"
        // ---------------------------------------------------------
        System.out.println("\n[4] Ανάθεση σε φορτηγό");

        // Ανάθεση φορτηγού: γράφει το id του στην παραγγελία και την περνά 2 -> 3.
        assignTruck("ORD-1", "ΙΚΥ-1234");
        // Η LOrder κρατά μόνο το id του φορτηγού, οπότε το ψάχνουμε για να τυπώσουμε την πινακίδα.
        Truck truck = findTruckById(order.getOrdTruckId());
        System.out.println("ORD-1 -> φορτηγό " + truck.getPlate()
                + ", κατάσταση: " + label(order.getOrdStatusId()));

        // ---------------------------------------------------------
        // Βήμα 5: Ολοκλήρωση και μη επιτρεπτή αλλαγή
        // ---------------------------------------------------------
        System.out.println("\n[5] Ολοκλήρωση");

        // Η παραγγελία φορτώθηκε και έφυγε: 3 -> 4.
        changeStatus("ORD-1", COMPLETED);
        System.out.println("ORD-1 -> " + label(order.getOrdStatusId()));

        // Λάθος περίπτωση: μια ολοκληρωμένη παραγγελία δεν ακυρώνεται.
        try {
            cancelOrder("ORD-1");
        } catch (IllegalStateException e) {
            System.out.println("Απορρίφθηκε: " + e.getMessage());
        }

        // ---------------------------------------------------------
        // Βήμα 6: Use case "Ακύρωση παραγγελίας"
        // ---------------------------------------------------------
        System.out.println("\n[6] Ακύρωση παραγγελίας");

        // Δεύτερη παραγγελία (5 τεμάχια του προϊόντος 20), που ακυρώνεται πριν ελεγχθεί: 1 -> 5.
        LOrder order2 = createOrder("HOMEMARKT", 20, 5, clerk);
        System.out.println("Νέα παραγγελία " + order2.getOrdCode()
                + ", κατάσταση: " + label(order2.getOrdStatusId()));
        cancelOrder("ORD-2");
        System.out.println("ORD-2 -> " + label(order2.getOrdStatusId()));

        // Λάθος περίπτωση: σε ακυρωμένη παραγγελία δεν ανατίθεται φορτηγό.
        try {
            assignTruck("ORD-2", "ΙΚΥ-1234");
        } catch (IllegalStateException e) {
            System.out.println("Απορρίφθηκε: " + e.getMessage());
        }

        // ---------------------------------------------------------
        // Βήμα 7: Use case "Προβολή παραγγελιών"
        // ---------------------------------------------------------
        System.out.println("\n[7] Λίστα παραγγελιών");

        // Τυπώνει όλες τις παραγγελίες της λίστας με κατάσταση και φορτηγό.
        printOrders();

        System.out.println("\n=== Τέλος demo ===");
    }

    // =============================================================
    // Αρχικά δεδομένα
    // =============================================================

    /** Προσθέτει πελάτη στη λίστα. Το id του είναι η θέση του στη λίστα (1, 2, ...). */
    static void addCustomer(Customer c) {
        c.setCustomerId(CUSTOMERS.size() + 1);
        CUSTOMERS.add(c);
    }

    /** Προσθέτει φορτηγό στη λίστα. Το id του είναι η θέση του στη λίστα (1, 2, ...). */
    static void addTruck(Truck t) {
        t.setTruckId(TRUCKS.size() + 1);
        TRUCKS.add(t);
    }

    // =============================================================
    // Use cases
    // =============================================================

    /**
     * Use case «Καταχώριση νέας παραγγελίας».
     * Ελέγχει ότι ο πελάτης υπάρχει και είναι ενεργός και ότι η ποσότητα είναι πάνω από 0.
     * Φτιάχνει LOrder με κωδικό ORD-n και κατάσταση «Σε διεκπεραίωση» και την προσθέτει στη λίστα.
     *
     * @throws IllegalArgumentException αν ο πελάτης δεν ισχύει ή η ποσότητα είναι 0 ή αρνητική
     */
    static LOrder createOrder(String customerCode, int itemId, int quantity, User clerk) {
        Customer c = findCustomer(customerCode);
        if (c == null || !c.isActive()) {
            throw new IllegalArgumentException("Ο πελάτης " + customerCode + " δεν υπάρχει ή είναι ανενεργός");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Η ποσότητα πρέπει να είναι μεγαλύτερη από 0");
        }
        // Η LOrder της ομάδας γεμίζει με setters, πεδίο προς πεδίο.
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

    /**
     * Use case «Ενημέρωση κατάστασης παραγγελίας».
     * Επιτρέπονται μόνο: 1 -> 2, 2 -> 3, 3 -> 4, και ακύρωση (5) από το 1 ή το 2.
     *
     * @throws IllegalStateException αν η αλλαγή δεν επιτρέπεται, π.χ. ακύρωση ολοκληρωμένης
     */
    static void changeStatus(String orderCode, int next) {
        LOrder o = findOrder(orderCode);
        int current = o.getOrdStatusId();
        // ok = true μόνο αν η αλλαγή είναι μία από τις επιτρεπτές.
        boolean ok = (current == IN_PROGRESS && (next == CHECKED || next == CANCELLED))
                || (current == CHECKED && (next == TO_LOAD || next == CANCELLED))
                || (current == TO_LOAD && next == COMPLETED);
        if (!ok) {
            throw new IllegalStateException(orderCode + ": δεν επιτρέπεται "
                    + label(current) + " -> " + label(next));
        }
        o.setOrdStatusId(next);
    }

    /**
     * Use case «Ανάθεση παραγγελίας σε φορτηγό».
     * Γίνεται μόνο σε ελεγμένη παραγγελία (κατάσταση 2). Γράφει το id του φορτηγού
     * στην παραγγελία και την περνά σε «Προς φόρτωση» (3).
     *
     * @throws IllegalStateException αν η παραγγελία δεν έχει ελεγχθεί
     */
    static void assignTruck(String orderCode, String plate) {
        LOrder o = findOrder(orderCode);
        Truck t = findTruck(plate);
        if (o.getOrdStatusId() != CHECKED) {
            throw new IllegalStateException(orderCode + ": ανάθεση μόνο σε ελεγμένη παραγγελία (τώρα: "
                    + label(o.getOrdStatusId()) + ")");
        }
        o.setOrdTruckId(t.getTruckId());
        changeStatus(orderCode, TO_LOAD);
    }

    /** Ακύρωση παραγγελίας: είναι αλλαγή κατάστασης σε 5, με τους ίδιους κανόνες. */
    static void cancelOrder(String orderCode) {
        changeStatus(orderCode, CANCELLED);
    }

    /**
     * Use case «Προβολή παραγγελιών».
     * Τυπώνει μία γραμμή για κάθε παραγγελία: κωδικό, ποσότητα, κατάσταση και φορτηγό.
     * Αν δεν έχει ανατεθεί φορτηγό (ordTruckId = 0), τυπώνει «-».
     */
    static void printOrders() {
        for (LOrder o : ORDERS) {
            Truck t = findTruckById(o.getOrdTruckId());
            String plate = (t == null) ? "-" : t.getPlate();
            System.out.println(o.getOrdCode()
                    + " | ποσότητα " + o.getOrdQuantity()
                    + " | " + label(o.getOrdStatusId())
                    + " | φορτηγό " + plate);
        }
        System.out.println("Σύνολο: " + ORDERS.size() + " παραγγελίες");
    }

    // =============================================================
    // Αναζητήσεις στις λίστες
    // =============================================================

    /** Το κείμενο μιας κατάστασης, π.χ. label(2) = «Ελέγχθηκε». */
    static String label(int statusId) {
        return LABELS[statusId];
    }

    /** Βρίσκει πελάτη με τον κωδικό του. Επιστρέφει null αν δεν υπάρχει. */
    static Customer findCustomer(String code) {
        for (Customer c : CUSTOMERS) {
            if (c.getCustomerCode().equals(code)) {
                return c;
            }
        }
        return null;
    }

    /** Βρίσκει φορτηγό με την πινακίδα του. Αν δεν υπάρχει, πετά IllegalArgumentException. */
    static Truck findTruck(String plate) {
        for (Truck t : TRUCKS) {
            if (t.getPlate().equals(plate)) {
                return t;
            }
        }
        throw new IllegalArgumentException("Δεν υπάρχει φορτηγό " + plate);
    }

    /** Βρίσκει φορτηγό με το id του (αυτό που κρατά η LOrder). Επιστρέφει null αν δεν υπάρχει. */
    static Truck findTruckById(int truckId) {
        for (Truck t : TRUCKS) {
            if (t.getTruckId() == truckId) {
                return t;
            }
        }
        return null;
    }

    /** Βρίσκει παραγγελία με τον κωδικό της. Αν δεν υπάρχει, πετά IllegalArgumentException. */
    static LOrder findOrder(String code) {
        for (LOrder o : ORDERS) {
            if (o.getOrdCode().equals(code)) {
                return o;
            }
        }
        throw new IllegalArgumentException("Δεν υπάρχει παραγγελία " + code);
    }
}
