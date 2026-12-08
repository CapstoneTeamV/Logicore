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

/**
 * Τα δεδομένα της εφαρμογής στη μνήμη, στη θέση της βάσης μέχρι να γραφτούν οι DAO.
 * Ένα σημείο για τις λίστες, τα ids (πριν: size()+1 στη Main και static μετρητής στη Receipt)
 * και τις αναζητήσεις. Τα services και τα UI (κονσόλα τώρα, Swing μετά) διαβάζουν από εδώ.
 */
public class DataStore {

    private final List<User> users = new ArrayList<>();
    private final List<Customer> customers = new ArrayList<>();
    private final List<StoragePosition> positions = new ArrayList<>();
    private final List<Truck> trucks = new ArrayList<>();
    private final List<Pallet> pallets = new ArrayList<>();
    private final List<Receipt> receipts = new ArrayList<>();
    private final List<CustomerOrder> orders = new ArrayList<>();
    private final List<PalletMovement> movements = new ArrayList<>();

    // --- προσθήκη: δίνει id = θέση στη λίστα (1, 2, ...) ---

    public User add(User u) {
        users.add(u);
        u.setUserId(users.size());
        return u;
    }

    /** Πρώτος αριθμητικός κωδικός πελάτη· οι επόμενοι αυξάνουν κατά 1. */
    public static final int FIRST_CUSTOMER_CODE = 1001;

    /** Αποθηκεύει τον πελάτη και του δίνει αριθμητικό κωδικό (1001, 1002, ...). */
    public Customer add(Customer c) {
        customers.add(c);
        c.setCustomerId(customers.size());
        c.setCustomerCode(FIRST_CUSTOMER_CODE + customers.size() - 1);
        return c;
    }

    public StoragePosition add(StoragePosition p) {
        positions.add(p);
        p.setPositionId(positions.size());
        return p;
    }

    public Truck add(Truck t) {
        trucks.add(t);
        t.setTruckId(trucks.size());
        return t;
    }

    public Pallet add(Pallet p) {
        pallets.add(p);
        return p;
    }

    public Receipt add(Receipt r) {
        receipts.add(r);
        r.setReceiptId(receipts.size());
        return r;
    }

    public CustomerOrder add(CustomerOrder o) {
        orders.add(o);
        o.setOrderId(orders.size());
        return o;
    }

    public PalletMovement add(PalletMovement m) {
        movements.add(m);
        m.setMovementId(movements.size());
        return m;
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
