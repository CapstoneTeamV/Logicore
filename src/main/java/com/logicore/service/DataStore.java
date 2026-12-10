package com.logicore.service;

import com.logicore.model.Customer;
import com.logicore.model.CustomerOrder;
import com.logicore.model.Pallet;
import com.logicore.model.PalletMovement;
import com.logicore.model.Receipt;
import com.logicore.model.StoragePosition;
import com.logicore.model.Truck;
import com.logicore.model.User;
import com.logicore.model.Zone;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Τα δεδομένα της εφαρμογής στη μνήμη. Ένα σημείο για τις λίστες, τα ids και τις αναζητήσεις.
 * Τα services και τα UI (κονσόλα και Swing) διαβάζουν από εδώ.
 *
 * <p>Με μια {@link Persistence} (π.χ. τη βάση MySQL μέσω JDBC) κάθε προσθήκη και κάθε αλλαγή
 * γράφεται και μόνιμα, και τα ids τα δίνει η βάση. Χωρίς αυτή ({@link Persistence#NONE}) όλα μένουν
 * στη μνήμη και το id είναι η θέση στη λίστα (1, 2, ...).
 */
public class DataStore {

    /** Πρώτος αριθμητικός κωδικός πελάτη· οι επόμενοι αυξάνουν κατά 1. */
    public static final int FIRST_CUSTOMER_CODE = 1001;

    private final List<User> users = new ArrayList<>();
    private final List<Customer> customers = new ArrayList<>();
    private final List<StoragePosition> positions = new ArrayList<>();
    private final List<Truck> trucks = new ArrayList<>();
    private final List<Pallet> pallets = new ArrayList<>();
    private final List<Receipt> receipts = new ArrayList<>();
    private final List<CustomerOrder> orders = new ArrayList<>();
    private final List<PalletMovement> movements = new ArrayList<>();

    private Persistence persistence = Persistence.NONE;
    private int transactionDepth;

    /**
     * Store πάνω σε μόνιμη αποθήκευση: φορτώνει ό,τι υπάρχει και από εκεί και πέρα γράφει κάθε αλλαγή.
     * Αν η αποθήκευση είναι άδεια (καινούργια βάση), βάζει τα αρχικά δεδομένα της {@link DemoData}.
     */
    public static DataStore open(Persistence persistence) {
        DataStore store = new DataStore();
        persistence.loadInto(store);
        store.persistence = persistence;
        if (store.users.isEmpty()) {
            store.transaction(() -> DemoData.fill(store));
        }
        return store;
    }

    /** true αν οι αλλαγές γράφονται και μόνιμα (βάση), false αν μένουν μόνο στη μνήμη. */
    public boolean isPersistent() {
        return persistence != Persistence.NONE;
    }

    // --- προσθήκη: πρώτα στη βάση (που δίνει το id), μετά στη λίστα ---
    // Αν η βάση αρνηθεί, η λίστα μένει όπως ήταν.

    public User add(User u) {
        persistence.insert(u);
        if (u.getUserId() == null) {
            u.setUserId(users.size() + 1);
        }
        users.add(u);
        return u;
    }

    /** Αποθηκεύει τον πελάτη και του δίνει αριθμητικό κωδικό (1001, 1002, ...). */
    public Customer add(Customer c) {
        if (c.getCustomerCode() == null) {
            c.setCustomerCode(FIRST_CUSTOMER_CODE + customers.size());
        }
        persistence.insert(c);
        if (c.getCustomerId() == null) {
            c.setCustomerId(customers.size() + 1);
        }
        customers.add(c);
        return c;
    }

    public StoragePosition add(StoragePosition p) {
        persistence.insert(p);
        if (p.getPositionId() == null) {
            p.setPositionId(positions.size() + 1);
        }
        positions.add(p);
        return p;
    }

    public Truck add(Truck t) {
        persistence.insert(t);
        if (t.getTruckId() == null) {
            t.setTruckId(trucks.size() + 1);
        }
        trucks.add(t);
        return t;
    }

    public Pallet add(Pallet p) {
        persistence.insert(p);
        pallets.add(p);
        return p;
    }

    public Receipt add(Receipt r) {
        persistence.insert(r);
        if (r.getReceiptId() == null) {
            r.setReceiptId(receipts.size() + 1);
        }
        receipts.add(r);
        return r;
    }

    public CustomerOrder add(CustomerOrder o) {
        persistence.insert(o);
        if (o.getOrderId() == null) {
            o.setOrderId(orders.size() + 1);
        }
        orders.add(o);
        return o;
    }

    public PalletMovement add(PalletMovement m) {
        persistence.insert(m);
        if (m.getMovementId() == null) {
            m.setMovementId(movements.size() + 1);
        }
        movements.add(m);
        return m;
    }

    // --- αλλαγές: τα services αλλάζουν το αντικείμενο και μετά το γράφουν εδώ ---

    public void update(User u) {
        persistence.update(u);
    }

    public void update(Receipt r) {
        persistence.update(r);
    }

    public void update(Pallet p) {
        persistence.update(p);
    }

    public void update(CustomerOrder o) {
        persistence.update(o);
    }

    /**
     * Τρέχει μια ενέργεια ως μία συναλλαγή (transaction): ή γράφονται όλες οι αλλαγές ή καμία.
     * Αν η ενέργεια αποτύχει, γίνεται rollback. Αν απέτυχε η βάση, η μνήμη ξαναφορτώνεται από τη βάση,
     * ώστε να μη μείνουν μισές αλλαγές στα αντικείμενα. Μια συναλλαγή μέσα σε άλλη ανήκει στην εξωτερική.
     */
    public <T> T transaction(Supplier<T> action) {
        if (transactionDepth > 0) {
            return action.get();
        }
        transactionDepth++;
        try {
            persistence.begin();
            T result = action.get();
            persistence.commit();
            return result;
        } catch (RuntimeException e) {
            safeRollback();
            if (e instanceof DataAccessException) {
                reload();
            }
            throw e;
        } finally {
            transactionDepth--;
        }
    }

    /** Όπως η {@link #transaction(Supplier)}, για ενέργεια χωρίς αποτέλεσμα. */
    public void transaction(Runnable action) {
        transaction(() -> {
            action.run();
            return null;
        });
    }

    private void safeRollback() {
        try {
            persistence.rollback();
        } catch (DataAccessException ignored) {
            // η σύνδεση μπορεί να έχει ήδη χαθεί· το αρχικό σφάλμα είναι αυτό που μετράει
            return;
        }
    }

    /** Αδειάζει τις λίστες και τις ξαναγεμίζει από τη μόνιμη αποθήκευση. */
    private void reload() {
        if (!isPersistent()) {
            return;
        }
        Persistence p = persistence;
        persistence = Persistence.NONE;    // το φόρτωμα δεν ξαναγράφει ό,τι διαβάζει
        users.clear();
        customers.clear();
        positions.clear();
        trucks.clear();
        pallets.clear();
        receipts.clear();
        orders.clear();
        movements.clear();
        try {
            p.loadInto(this);
        } finally {
            persistence = p;
        }
    }

    // --- λίστες μόνο για ανάγνωση ---

    public List<User> getUsers() {
        return Collections.unmodifiableList(users);
    }

    public List<Customer> getCustomers() {
        return Collections.unmodifiableList(customers);
    }

    public List<StoragePosition> getPositions() {
        return Collections.unmodifiableList(positions);
    }

    public List<Truck> getTrucks() {
        return Collections.unmodifiableList(trucks);
    }

    public List<Pallet> getPallets() {
        return Collections.unmodifiableList(pallets);
    }

    public List<Receipt> getReceipts() {
        return Collections.unmodifiableList(receipts);
    }

    public List<CustomerOrder> getOrders() {
        return Collections.unmodifiableList(orders);
    }

    public List<PalletMovement> getMovements() {
        return Collections.unmodifiableList(movements);
    }

    // --- αναζητήσεις ---

    public Optional<User> findUser(String username) {
        return users.stream().filter(u -> u.getUsername().equalsIgnoreCase(username.trim())).findFirst();
    }

    public Optional<Customer> findCustomer(int code) {
        return customers.stream().filter(c -> c.getCustomerCode() == code).findFirst();
    }

    public Optional<Customer> findCustomerByVat(String vat) {
        return customers.stream().filter(c -> c.getVatNumber().equals(vat.trim())).findFirst();
    }

    public Optional<StoragePosition> findPosition(String code) {
        return positions.stream().filter(p -> p.getCode().equalsIgnoreCase(code.trim())).findFirst();
    }

    public Optional<Truck> findTruck(String plate) {
        return trucks.stream().filter(t -> t.getPlate().equalsIgnoreCase(plate.trim())).findFirst();
    }

    public Optional<Receipt> findReceipt(String code) {
        return receipts.stream().filter(r -> r.getReceiptCode().equalsIgnoreCase(code.trim())).findFirst();
    }

    public Optional<CustomerOrder> findOrder(String code) {
        return orders.stream().filter(o -> o.getOrderCode().equalsIgnoreCase(code.trim())).findFirst();
    }

    /** Παλέτα με το κλειδί της: πελάτης + κωδικός (Τ7). */
    public Optional<Pallet> findPallet(Customer customer, String palletCode) {
        return pallets.stream()
                .filter(p -> p.getCustomer().equals(customer) && p.getPalletCode().equalsIgnoreCase(palletCode.trim()))
                .findFirst();
    }

    public List<Pallet> palletsOf(Customer customer) {
        List<Pallet> list = new ArrayList<>();
        for (Pallet p : pallets) {
            if (p.getCustomer().equals(customer)) {
                list.add(p);
            }
        }
        return list;
    }

    public List<PalletMovement> movementsOf(Pallet pallet) {
        List<PalletMovement> list = new ArrayList<>();
        for (PalletMovement m : movements) {
            if (m.getPallet().equals(pallet)) {
                list.add(m);
            }
        }
        return list;
    }

    /** Η ανοιχτή παραγγελία που έχει δεσμεύσει την παλέτα, αν υπάρχει (Τ11). */
    public Optional<CustomerOrder> openOrderOf(Pallet pallet) {
        return orders.stream()
                .filter(o -> o.getStatus().isOpen() && o.getPallets().contains(pallet))
                .findFirst();
    }

    /** Η πρώτη ελεύθερη θέση της ζώνης. */
    public Optional<StoragePosition> firstFreePosition(Zone zone) {
        return positions.stream().filter(p -> p.getZone() == zone && p.isAvailable()).findFirst();
    }

    public long freePositions(Zone zone) {
        return positions.stream().filter(p -> p.getZone() == zone && p.isAvailable()).count();
    }

    public long totalPositions(Zone zone) {
        return positions.stream().filter(p -> p.getZone() == zone && p.isActive()).count();
    }
}
