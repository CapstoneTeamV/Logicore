package com.logicore.service;

import com.logicore.model.Customer;
import com.logicore.model.StoragePosition;
import com.logicore.model.Truck;
import com.logicore.model.TruckType;
import com.logicore.model.User;
import com.logicore.model.Zone;

/**
 * Αρχικά δεδομένα (στη μνήμη, ή στην πρώτη εκκίνηση με άδεια βάση): ένας χρήστης ανά ρόλο,
 * δύο πελάτες (κωδικοί 1001 και 1002), θέσεις στις 3 ζώνες και δύο φορτηγά. Όλοι οι κωδικοί είναι 1234.
 */
public final class DemoData {

    public static final String DEMO_PASSWORD = "1234";

    private DemoData() {
    }

    /** Νέο store στη μνήμη με τα αρχικά δεδομένα. */
    public static DataStore create() {
        DataStore store = new DataStore();
        fill(store);
        return store;
    }

    /** Βάζει τα αρχικά δεδομένα σε άδειο store (και στη βάση, αν το store γράφει σε βάση). */
    public static void fill(DataStore store) {
        store.add(new User("admin", "Γιώργος Αδάμου", DEMO_PASSWORD, User.Role.ADMIN));
        store.add(new User("clerk", "Μαρία Παπαδοπούλου", DEMO_PASSWORD, User.Role.CLERK));
        store.add(new User("warehouse", "Νίκος Αποθηκάρης", DEMO_PASSWORD, User.Role.WAREHOUSE));
        store.add(new User("manager", "Ελένη Διευθύντρια", DEMO_PASSWORD, User.Role.MANAGER));

        store.add(new Customer("Home Markt ΑΕ", "094000001"));
        store.add(new Customer("Electro Βορείου ΑΕ", "094000002"));

        for (int i = 1; i <= 10; i++) {
            store.add(new StoragePosition(String.format("ST-%03d", i), Zone.STANDARD));
        }
        for (int i = 1; i <= 6; i++) {
            store.add(new StoragePosition(String.format("HF-%03d", i), Zone.HALF));
        }
        for (int i = 1; i <= 4; i++) {
            store.add(new StoragePosition(String.format("AD-%03d", i), Zone.ADR));
        }

        store.add(new Truck("ΙΚΥ-1234", TruckType.LARGE, 33));
        store.add(new Truck("ΝΗΒ-5678", TruckType.SMALL, 8));
    }
}
