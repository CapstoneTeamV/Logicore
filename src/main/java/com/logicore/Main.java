package com.logicore;

import com.logicore.model.Customer;
import com.logicore.model.Order;
import com.logicore.model.Truck;
import com.logicore.model.User;
import com.logicore.service.OrderService;

/**
 * Demo της εφαρμογής LogiCore 3PL.
 * Δείχνει τρία use cases με δεδομένα στη μνήμη (ArrayList), χωρίς μενού και χωρίς βάση:
 * καταχώριση παραγγελίας, ενημέρωση κατάστασης, ανάθεση σε φορτηγό.
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        System.out.println("=== LogiCore 3PL - Demo παραγγελιών ===");

        // Το service κρατά πελάτες, φορτηγά και παραγγελίες σε ArrayList.
        OrderService service = new OrderService();

        // ---------------------------------------------------------
        // Βήμα 1: Αρχικά δεδομένα
        // ---------------------------------------------------------
        System.out.println("\n[1] Αρχικά δεδομένα");

        service.addCustomer(new Customer("HOMEMARKT", "Home Markt ΑΕ", "094000001"));
        service.addTruck(new Truck("ΙΚΥ-1234", Truck.Type.LARGE));
        User clerk = new User("mpapadopoulou", "Μαρία Παπαδοπούλου", "1234", User.Role.CLERK);

        System.out.println("Πελάτης: HOMEMARKT");
        System.out.println("Φορτηγό: ΙΚΥ-1234");
        System.out.println("Χρήστης: " + clerk.getFullName() + " (" + clerk.getRole().getLabel() + ")");

        // ---------------------------------------------------------
        // Βήμα 2: Use case "Καταχώριση νέας παραγγελίας"
        // ---------------------------------------------------------
        System.out.println("\n[2] Καταχώριση νέας παραγγελίας");

        Order order = service.createOrder("HOMEMARKT", 10, 12, clerk);
        System.out.println("Νέα παραγγελία " + order.getOrderCode()
                + ", κατάσταση: " + order.getStatus().getLabel());

        // Λάθος περίπτωση: ποσότητα 0. Το σύστημα την απορρίπτει.
        try {
            service.createOrder("HOMEMARKT", 10, 0, clerk);
        } catch (IllegalArgumentException e) {
            System.out.println("Απορρίφθηκε: " + e.getMessage());
        }

        // ---------------------------------------------------------
        // Βήμα 3: Use case "Ενημέρωση κατάστασης παραγγελίας"
        // ---------------------------------------------------------
        System.out.println("\n[3] Ενημέρωση κατάστασης");

        service.changeStatus("ORD-1", Order.Status.CHECKED);
        System.out.println("ORD-1 -> " + order.getStatus().getLabel());

        // ---------------------------------------------------------
        // Βήμα 4: Use case "Ανάθεση παραγγελίας σε φορτηγό"
        // ---------------------------------------------------------
        System.out.println("\n[4] Ανάθεση σε φορτηγό");

        service.assignTruck("ORD-1", "ΙΚΥ-1234");
        System.out.println("ORD-1 -> φορτηγό " + order.getTruck().getPlate()
                + ", κατάσταση: " + order.getStatus().getLabel());

        // ---------------------------------------------------------
        // Βήμα 5: Ολοκλήρωση και μη επιτρεπτή αλλαγή
        // ---------------------------------------------------------
        System.out.println("\n[5] Ολοκλήρωση");

        service.changeStatus("ORD-1", Order.Status.COMPLETED);
        System.out.println("ORD-1 -> " + order.getStatus().getLabel());

        // Λάθος περίπτωση: μια ολοκληρωμένη παραγγελία δεν ακυρώνεται.
        try {
            service.cancelOrder("ORD-1");
        } catch (IllegalStateException e) {
            System.out.println("Απορρίφθηκε: " + e.getMessage());
        }

        System.out.println("\n=== Τέλος demo ===");
    }
}
