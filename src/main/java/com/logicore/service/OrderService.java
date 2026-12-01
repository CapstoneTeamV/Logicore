package com.logicore.service;

import com.logicore.model.Customer;
import com.logicore.model.Order;
import com.logicore.model.Truck;
import com.logicore.model.User;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Use cases παραγγελιών: καταχώριση, αλλαγή κατάστασης, ανάθεση σε φορτηγό, ακύρωση.
 * Όλα τα δεδομένα κρατιούνται στη μνήμη σε ArrayList (χωρίς βάση σε αυτή τη φάση).
 */
public class OrderService {

    private final List<Customer> customers = new ArrayList<>();
    private final List<Truck>    trucks    = new ArrayList<>();
    private final List<Order>    orders    = new ArrayList<>();

    // --- αρχικά δεδομένα ---

    public void addCustomer(Customer c) {
        if (findCustomer(c.getCustomerCode()) != null) {
            throw new IllegalArgumentException("Υπάρχει ήδη πελάτης " + c.getCustomerCode());
        }
        c.setCustomerId(customers.size() + 1);
        customers.add(c);
    }

    public void addTruck(Truck t) {
        if (findTruck(t.getPlate()) != null) {
            throw new IllegalArgumentException("Υπάρχει ήδη φορτηγό " + t.getPlate());
        }
        t.setTruckId(trucks.size() + 1);
        trucks.add(t);
    }

    // --- use cases ---

    /** Καταχώριση νέας παραγγελίας. Ο κωδικός δίνεται αυτόματα (ORD-1, ORD-2, ...). */
    public Order createOrder(String customerCode, int productId, int quantity, User createdBy) {
        Customer c = findCustomer(customerCode);
        if (c == null) {
            throw new IllegalArgumentException("Δεν υπάρχει πελάτης " + customerCode);
        }
        if (!c.isActive()) {
            throw new IllegalArgumentException("Ο πελάτης " + customerCode + " είναι ανενεργός");
        }
        int id = orders.size() + 1;
        Order o = new Order("ORD-" + id, c, productId, quantity, createdBy);
        o.setOrderId(id);
        orders.add(o);
        return o;
    }

    /** Ενημέρωση κατάστασης παραγγελίας. */
    public void changeStatus(String orderCode, Order.Status next) {
        requireOrder(orderCode).changeStatus(next);
    }

    /** Ανάθεση παραγγελίας σε φορτηγό. */
    public void assignTruck(String orderCode, String plate) {
        Truck t = findTruck(plate);
        if (t == null) {
            throw new IllegalArgumentException("Δεν υπάρχει φορτηγό " + plate);
        }
        requireOrder(orderCode).assignTruck(t);
    }

    /** Ακύρωση παραγγελίας. */
    public void cancelOrder(String orderCode) {
        requireOrder(orderCode).changeStatus(Order.Status.CANCELLED);
    }

    // --- αναζητήσεις ---

    public Customer findCustomer(String code) {
        for (Customer c : customers) {
            if (c.getCustomerCode().equalsIgnoreCase(code)) {
                return c;
            }
        }
        return null;
    }

    public Truck findTruck(String plate) {
        for (Truck t : trucks) {
            if (t.getPlate().equalsIgnoreCase(plate)) {
                return t;
            }
        }
        return null;
    }

    public Order findOrder(String code) {
        for (Order o : orders) {
            if (o.getOrderCode().equalsIgnoreCase(code)) {
                return o;
            }
        }
        return null;
    }

    public List<Order> findByStatus(Order.Status status) {
        List<Order> result = new ArrayList<>();
        for (Order o : orders) {
            if (o.getStatus() == status) {
                result.add(o);
            }
        }
        return result;
    }

    public List<Customer> getCustomers() {
        return Collections.unmodifiableList(customers);
    }

    public List<Truck> getTrucks() {
        return Collections.unmodifiableList(trucks);
    }

    public List<Order> getOrders() {
        return Collections.unmodifiableList(orders);
    }

    private Order requireOrder(String code) {
        Order o = findOrder(code);
        if (o == null) {
            throw new IllegalArgumentException("Δεν υπάρχει παραγγελία " + code);
        }
        return o;
    }
}
