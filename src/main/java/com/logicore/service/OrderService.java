package com.logicore.service;

import static com.logicore.service.AuthService.requireRole;

import com.logicore.model.Customer;
import com.logicore.model.CustomerOrder;
import com.logicore.model.MovementKind;
import com.logicore.model.OrderStatus;
import com.logicore.model.Pallet;
import com.logicore.model.PalletMovement;
import com.logicore.model.StoragePosition;
import com.logicore.model.Truck;
import com.logicore.model.User;
import com.logicore.model.Zone;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Παραγγελίες μεταφοράς: καταχώριση, αλλαγές κατάστασης, ανάθεση φορτηγού.
 * Οι κανόνες που ήταν μέσα στη Main (createOrder, changeStatus, assignTruck, cancelOrder) είναι τώρα εδώ,
 * ώστε να τους χρησιμοποιούν η κονσόλα και το Swing GUI.
 */
public class OrderService {

    private final DataStore store;
    private final Clock clock;

    public OrderService(DataStore store, Clock clock) {
        this.store = store;
        this.clock = clock;
    }

    /**
     * Καταχώριση νέας παραγγελίας από τον Υπάλληλο (Τ23). Οι παλέτες πρέπει να είναι του ίδιου πελάτη,
     * μέσα στην αποθήκη (Τ17) και όχι σε άλλη ανοιχτή παραγγελία (Τ11).
     */
    public CustomerOrder create(User by, Customer customer, String postalCode, String address,
                                LocalDate onDemandDate, List<Pallet> pallets) {
        requireRole(by, User.Role.CLERK);
        if (!customer.isActive()) {
            throw new BusinessRuleException("Ο πελάτης " + customer.getCustomerCode() + " είναι ανενεργός");
        }
        if (pallets == null || pallets.isEmpty()) {
            throw new BusinessRuleException("Η παραγγελία πρέπει να έχει τουλάχιστον μία παλέτα");
        }
        String code = String.format("ORD-%04d", store.getOrders().size() + 1);
        CustomerOrder order = new CustomerOrder(code, customer, postalCode, address, onDemandDate, by);
        for (Pallet p : pallets) {
            if (!p.isInWarehouse()) {
                throw new BusinessRuleException("Η παλέτα " + p.getPalletCode() + " δεν είναι στην αποθήκη");
            }
            Optional<CustomerOrder> other = store.openOrderOf(p);
            if (other.isPresent()) {
                throw new BusinessRuleException("Η παλέτα " + p.getPalletCode() + " είναι ήδη στην παραγγελία "
                        + other.get().getOrderCode());
            }
            try {
                order.addPallet(p);
            } catch (IllegalArgumentException e) {
                throw new BusinessRuleException(e.getMessage());
            }
        }
        return store.transaction(() -> store.add(order));    // παραγγελία, παλέτες και ιστορικό μαζί
    }

    /**
     * Αλλαγή κατάστασης με έλεγχο ρόλου (Τ23) και τις συνέπειες στις παλέτες:
     * στη «Φορτώθηκε» αποδεσμεύονται οι θέσεις και γράφεται έξοδος (Τ14, Τ25α),
     * στη «Δεν παραδόθηκε» οι παλέτες παίρνουν νέα θέση και γράφεται επιστροφή (Τ22).
     */
    public void changeStatus(User by, CustomerOrder order, OrderStatus next) {
        requireRole(by, next.requiredRole());
        if (!order.getStatus().canMoveTo(next)) {
            throw new BusinessRuleException(order.getOrderCode() + ": δεν επιτρέπεται "
                    + order.getStatus().getLabel() + " → " + next.getLabel());
        }
        store.transaction(() -> {
            if (next == OrderStatus.LOADED) {
                load(by, order);
            } else if (next == OrderStatus.NOT_DELIVERED) {
                returnToWarehouse(by, order);
            } else if (next == OrderStatus.IN_PROCESS && order.getStatus() == OrderStatus.NOT_DELIVERED) {
                order.setTruck(null);   // επαναδρομολόγηση: χρειάζεται νέα ανάθεση φορτηγού
            }
            order.changeStatus(next, by);
            store.update(order);
        });
    }

    /** Ακύρωση από τον Αποθηκάριο, μόνο πριν τη «Φορτώθηκε» (Τ18). */
    public void cancel(User by, CustomerOrder order) {
        changeStatus(by, order, OrderStatus.CANCELLED);
    }

    /**
     * Ανάθεση φορτηγού από τον Αποθηκάριο, πριν τη φόρτωση. Ελέγχει τη χωρητικότητα σε ισοδύναμα
     * standard μαζί με τις άλλες παραγγελίες που περιμένουν φόρτωση στο ίδιο φορτηγό (Τ19, Τ20).
     */
    public void assignTruck(User by, CustomerOrder order, Truck truck) {
        requireRole(by, User.Role.WAREHOUSE);
        OrderStatus s = order.getStatus();
        if (s != OrderStatus.IN_PROCESS && s != OrderStatus.CHECKED) {
            throw new BusinessRuleException("Ανάθεση φορτηγού μόνο σε παραγγελία «Σε διεκπεραίωση» ή «Ελέγχθηκε»");
        }
        if (!truck.isActive()) {
            throw new BusinessRuleException("Το φορτηγό " + truck.getPlate() + " είναι ανενεργό");
        }
        double load = loadWaiting(truck, order) + order.totalEquivalent();
        if (load > truck.getCapacity()) {
            throw new BusinessRuleException("Το φορτηγό " + truck.getPlate() + " χωράει " + truck.getCapacity()
                    + " θέσεις, θα χρειαστούν " + load);
        }
        store.transaction(() -> {
            order.setTruck(truck);
            store.update(order);
        });
    }

    /** Θέσεις που έχουν ήδη δεσμευτεί στο φορτηγό από άλλες παραγγελίες που δεν έχουν φορτωθεί. */
    public double loadWaiting(Truck truck, CustomerOrder except) {
        double sum = 0;
        for (CustomerOrder o : store.getOrders()) {
            boolean waiting = o.getStatus() == OrderStatus.IN_PROCESS || o.getStatus() == OrderStatus.CHECKED;
            if (o != except && waiting && o.getTruck() == truck) {
                sum += o.totalEquivalent();
            }
        }
        return sum;
    }

    private void load(User by, CustomerOrder order) {
        if (order.getTruck() == null) {
            throw new BusinessRuleException(order.getOrderCode() + ": δεν έχει ανατεθεί φορτηγό");
        }
        LocalDateTime now = LocalDateTime.now(clock);
        for (Pallet p : order.getPallets()) {
            if (p.getPosition() != null) {
                p.getPosition().release();
                store.update(p);
            }
            PalletMovement m = new PalletMovement(p, MovementKind.OUT, now, by);
            m.setOrder(order);
            store.add(m);
        }
    }

    private void returnToWarehouse(User by, CustomerOrder order) {
        new ReceiptService(store, clock).checkFreePositions(order.getPallets());
        LocalDateTime now = LocalDateTime.now(clock);
        for (Pallet p : order.getPallets()) {
            StoragePosition pos = store.firstFreePosition(Zone.forPallet(p)).orElseThrow();
            pos.assignPallet(p);
            store.update(p);
            PalletMovement m = new PalletMovement(p, MovementKind.RETURN, now, by);
            m.setOrder(order);
            store.add(m);
        }
    }
}
