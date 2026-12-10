package com.logicore.dao;

import com.logicore.model.Customer;
import com.logicore.model.CustomerOrder;
import com.logicore.model.Pallet;
import com.logicore.model.PalletMovement;
import com.logicore.model.Receipt;
import com.logicore.model.StoragePosition;
import com.logicore.model.Truck;
import com.logicore.model.User;
import com.logicore.service.DataAccessException;
import com.logicore.service.DataStore;
import com.logicore.service.Persistence;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Μόνιμη αποθήκευση στη βάση MySQL με JDBC (σχήμα: {@code logicore_db.sql}).
 * Μία σύνδεση για όλη την εφαρμογή (εφαρμογή γραφείου, ένας χρήστης τη φορά ανά παράθυρο).
 * Κάθε μέθοδος αναθέτει τη δουλειά στον DAO του πίνακα και μετατρέπει το {@link SQLException}
 * σε {@link DataAccessException} με ελληνικό μήνυμα.
 */
public class JdbcPersistence implements Persistence, AutoCloseable {

    /** Ένα βήμα που μπορεί να ρίξει SQLException. */
    @FunctionalInterface
    private interface SqlAction {
        void run() throws SQLException;
    }

    private final Connection con;
    private final UserDao users;
    private final CustomerDao customers;
    private final StoragePositionDao positions;
    private final TruckDao trucks;
    private final ReceiptDao receipts;
    private final PalletDao pallets;
    private final OrderDao orders;
    private final PalletMovementDao movements;

    /** Ανοίγει σύνδεση στη βάση. */
    public JdbcPersistence(Database db) {
        this(connect(db));
    }

    /** Πάνω σε σύνδεση που άνοιξε κάποιος άλλος (π.χ. στα tests). */
    public JdbcPersistence(Connection con) {
        this.con = con;
        this.users = new UserDao(con);
        this.customers = new CustomerDao(con);
        this.positions = new StoragePositionDao(con);
        this.trucks = new TruckDao(con);
        this.receipts = new ReceiptDao(con);
        this.pallets = new PalletDao(con);
        this.orders = new OrderDao(con);
        this.movements = new PalletMovementDao(con);
    }

    private static Connection connect(Database db) {
        try {
            return db.connect();
        } catch (SQLException e) {
            throw new DataAccessException("Δεν έγινε σύνδεση στη βάση " + db.getUrl() + ": " + e.getMessage(), e);
        }
    }

    private void run(String what, SqlAction action) {
        try {
            action.run();
        } catch (SQLException e) {
            throw new DataAccessException("Σφάλμα βάσης (" + what + "): " + e.getMessage(), e);
        }
    }

    /** Διαβάζει όλους τους πίνακες με τη σειρά των εξαρτήσεων και γεμίζει το store. */
    @Override
    public void loadInto(DataStore store) {
        run("φόρτωση", () -> {
            Lookup lookup = new Lookup();
            for (User u : users.findAll()) {
                lookup.users.put(u.getUserId(), store.add(u));
            }
            for (Customer c : customers.findAll()) {
                lookup.customers.put(c.getCustomerId(), store.add(c));
            }
            for (StoragePosition p : positions.findAll()) {
                lookup.positions.put(p.getPositionId(), store.add(p));
            }
            for (Truck t : trucks.findAll()) {
                lookup.trucks.put(t.getTruckId(), store.add(t));
            }
            for (Receipt r : receipts.findAll(lookup)) {
                lookup.receipts.put(r.getReceiptId(), store.add(r));
            }
            for (Pallet p : pallets.findAll(lookup)) {
                store.add(p);
            }
            for (CustomerOrder o : orders.findAll(lookup)) {
                store.add(o);
            }
            for (PalletMovement m : movements.findAll(lookup)) {
                store.add(m);
            }
        });
    }

    @Override
    public void insert(User u) {
        run("νέος χρήστης", () -> users.insert(u));
    }

    @Override
    public void insert(Customer c) {
        run("νέος πελάτης", () -> customers.insert(c));
    }

    @Override
    public void insert(StoragePosition p) {
        run("νέα θέση", () -> positions.insert(p));
    }

    @Override
    public void insert(Truck t) {
        run("νέο φορτηγό", () -> trucks.insert(t));
    }

    @Override
    public void insert(Receipt r) {
        run("νέα παραλαβή", () -> receipts.insert(r));
    }

    @Override
    public void insert(Pallet p) {
        run("νέα παλέτα", () -> pallets.insert(p));
    }

    @Override
    public void insert(CustomerOrder o) {
        run("νέα παραγγελία", () -> orders.insert(o));
    }

    @Override
    public void insert(PalletMovement m) {
        run("κίνηση παλέτας", () -> movements.insert(m));
    }

    @Override
    public void update(User u) {
        run("χρήστης", () -> users.update(u));
    }

    @Override
    public void update(Receipt r) {
        run("παραλαβή", () -> receipts.update(r));
    }

    @Override
    public void update(Pallet p) {
        run("θέση παλέτας", () -> pallets.updatePosition(p));
    }

    @Override
    public void update(CustomerOrder o) {
        run("παραγγελία", () -> orders.update(o));
    }

    @Override
    public void begin() {
        run("έναρξη συναλλαγής", () -> con.setAutoCommit(false));
    }

    @Override
    public void commit() {
        run("commit", () -> {
            con.commit();
            con.setAutoCommit(true);
        });
    }

    @Override
    public void rollback() {
        run("rollback", () -> {
            con.rollback();
            con.setAutoCommit(true);
        });
    }

    @Override
    public void close() {
        run("κλείσιμο σύνδεσης", con::close);
    }
}
