package com.logicore.service;

import com.logicore.model.Customer;
import com.logicore.model.CustomerOrder;
import com.logicore.model.Pallet;
import com.logicore.model.PalletMovement;
import com.logicore.model.Receipt;
import com.logicore.model.StoragePosition;
import com.logicore.model.Truck;
import com.logicore.model.User;

/**
 * Πού γράφονται μόνιμα τα δεδομένα του {@link DataStore}. Η υλοποίηση με JDBC είναι η
 * {@code com.logicore.dao.JdbcPersistence}. Η {@link #NONE} δεν γράφει πουθενά: τα δεδομένα
 * μένουν μόνο στη μνήμη (tests, εκτέλεση χωρίς βάση).
 *
 * <p>Κάθε {@code insert} συμπληρώνει το id που έδωσε η βάση (AUTO_INCREMENT). Κάθε {@code update}
 * γράφει τα πεδία που αλλάζουν τα services. Σφάλμα της βάσης γίνεται {@link DataAccessException}.
 */
public interface Persistence {

    /** Καμία μόνιμη αποθήκευση: όλα στη μνήμη. */
    Persistence NONE = new Persistence() {
    };

    /** Γεμίζει το store με όσα είναι αποθηκευμένα (χωρίς να τα ξαναγράψει). */
    default void loadInto(DataStore store) {
    }

    default void insert(User u) {
    }

    default void insert(Customer c) {
    }

    default void insert(StoragePosition p) {
    }

    default void insert(Truck t) {
    }

    default void insert(Receipt r) {
    }

    /** Η παλέτα γράφεται μαζί με την παραλαβή και τη θέση της. */
    default void insert(Pallet p) {
    }

    /** Η παραγγελία γράφεται μαζί με τις παλέτες και το ιστορικό της. */
    default void insert(CustomerOrder o) {
    }

    default void insert(PalletMovement m) {
    }

    /** Ενεργός ή όχι. */
    default void update(User u) {
    }

    /** Κατάσταση και στοιχεία παραλαβής. */
    default void update(Receipt r) {
    }

    /** Τρέχουσα θέση (ή καμία, όταν φορτώνεται). */
    default void update(Pallet p) {
    }

    /** Κατάσταση, φορτηγό και οι νέες εγγραφές ιστορικού. */
    default void update(CustomerOrder o) {
    }

    default void begin() {
    }

    default void commit() {
    }

    default void rollback() {
    }
}
