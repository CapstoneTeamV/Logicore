package com.logicore;

import com.logicore.model.Customer;
import com.logicore.model.Order;
import com.logicore.model.Truck;
import com.logicore.model.User;
import com.logicore.service.OrderService;

/**
 * Σημείο εκκίνησης της εφαρμογής LogiCore 3PL.
 * Τρέχει ένα σταθερό σενάριο για τα use cases των παραγγελιών, χωρίς μενού και χωρίς βάση.
 */
public final class Main {

    private Main() {
    }

    /**
     * Τρέχει το σενάριο επίδειξης.
     *
     * @param args δεν χρησιμοποιούνται
     */
    public static void main(String[] args) {
        System.out.println("=== LogiCore 3PL - Σενάριο παραγγελιών ===");
        OrderService service = new OrderService();

        step(1, "Αρχικά δεδομένα");
        service.addCustomer(new Customer("HOMEMARKT", "Home Markt ΑΕ", "094000001"));
        Customer oldCo = new Customer("OLDCO", "Old Company ΕΠΕ", "094000002");
        oldCo.deactivate();
        service.addCustomer(oldCo);
        User clerk = new User("mpapadopoulou", "Μαρία Παπαδοπούλου", "1234", User.Role.CLERK);
        User storekeeper = new User("gnikolaou", "Γιώργος Νικολάου", "1234", User.Role.WAREHOUSE);
        service.addTruck(new Truck("ΙΚΥ-1234", Truck.Type.LARGE));
        service.addTruck(new Truck("ΙΚΥ-5678", Truck.Type.SMALL));
        for (Customer c : service.getCustomers()) {
            System.out.println("  Πελάτης: " + c.getCustomerCode() + (c.isActive() ? " (ενεργός)" : " (ανενεργός)"));
        }
        System.out.println("  Χρήστης: " + clerk.getUsername() + " (" + clerk.getRole().getLabel() + ")");
        System.out.println("  Χρήστης: " + storekeeper.getUsername() + " (" + storekeeper.getRole().getLabel() + ")");
        for (Truck t : service.getTrucks()) {
            System.out.println("  Φορτηγό: " + t);
        }

        step(2, "Καταχώριση νέας παραγγελίας");
        tryCreate(service, "HOMEMARKT", 10, 12, clerk);
        tryCreate(service, "HOMEMARKT", 11, 4, clerk);
        tryCreate(service, "OLDCO", 10, 5, clerk);
        tryCreate(service, "HOMEMARKT", 10, 0, clerk);
        tryCreate(service, "AGNOSTOS", 10, 3, clerk);

        step(3, "Ενημέρωση κατάστασης");
        tryStatus(service, "ORD-1", Order.Status.CHECKED);

        step(4, "Ανάθεση σε φορτηγό");
        tryAssign(service, "ORD-1", "ΙΚΥ-1234");
        tryAssign(service, "ORD-2", "ΙΚΥ-5678");

        step(5, "Ακύρωση και μη επιτρεπτή μετάβαση");
        tryStatus(service, "ORD-2", Order.Status.CANCELLED);
        tryStatus(service, "ORD-2", Order.Status.CHECKED);

        step(6, "Ολοκλήρωση");
        tryStatus(service, "ORD-1", Order.Status.COMPLETED);

        step(7, "Τελική κατάσταση παραγγελιών");
        for (Order o : service.getOrders()) {
            System.out.printf("  %-6s %-10s ποσ. %-3d %-15s %s%n", o.getOrderCode(),
                    o.getCustomer().getCustomerCode(), o.getQuantity(), o.getStatus().getLabel(),
                    o.getTruck() == null ? "-" : o.getTruck().getPlate());
        }
        System.out.println("  Ολοκληρωμένες: " + service.findByStatus(Order.Status.COMPLETED).size()
                + ", ακυρωμένες: " + service.findByStatus(Order.Status.CANCELLED).size());

        System.out.println();
        System.out.println("=== Τέλος σεναρίου ===");
    }

    private static void step(int n, String title) {
        System.out.println();
        System.out.println("[" + n + "] " + title);
    }

    private static void tryCreate(OrderService s, String customer, int product, int qty, User by) {
        try {
            Order o = s.createOrder(customer, product, qty, by);
            System.out.println("  OK  " + o.getOrderCode() + "  " + customer + "  προϊόν " + product
                    + "  ποσ. " + qty + "  -> " + o.getStatus().getLabel());
        } catch (IllegalArgumentException e) {
            rejected(e);
        }
    }

    private static void tryStatus(OrderService s, String code, Order.Status next) {
        try {
            String before = s.findOrder(code).getStatus().getLabel();
            s.changeStatus(code, next);
            System.out.println("  " + code + ": " + before + " -> " + next.getLabel());
        } catch (IllegalArgumentException | IllegalStateException e) {
            rejected(e);
        }
    }

    private static void tryAssign(OrderService s, String code, String plate) {
        try {
            s.assignTruck(code, plate);
            System.out.println("  " + code + " -> " + plate + ", κατάσταση: "
                    + s.findOrder(code).getStatus().getLabel());
        } catch (IllegalArgumentException | IllegalStateException e) {
            rejected(e);
        }
    }

    private static void rejected(RuntimeException e) {
        System.out.println("  Απορρίφθηκε: " + e.getMessage());
    }
}
