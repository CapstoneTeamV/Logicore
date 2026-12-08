package com.logicore.service;

import static com.logicore.service.AuthService.requireRole;

import com.logicore.model.Customer;
import com.logicore.model.StoragePosition;
import com.logicore.model.Truck;
import com.logicore.model.TruckType;
import com.logicore.model.User;
import com.logicore.model.Zone;

/**
 * Βασικά δεδομένα: πελάτες, χρήστες, θέσεις αποθήκευσης, φορτηγά.
 * Πελάτη καταχωρίζει ο Υπάλληλος (Π1.8). Χρήστες, θέσεις και φορτηγά ο Admin (Π1.4).
 * Τίποτα δεν διαγράφεται, μόνο απενεργοποιείται (Π1.5).
 */
public class MasterDataService {

    private final DataStore store;

    public MasterDataService(DataStore store) {
        this.store = store;
    }

    /** Νέος πελάτης. Αν το ΑΦΜ υπάρχει ήδη, δεν φτιάχνεται δεύτερος (Π1.7). */
    public Customer addCustomer(User by, String code, String name, String vat, String phone, String email) {
        requireRole(by, User.Role.CLERK, User.Role.ADMIN);
        Customer c = new Customer(code, name, vat);
        c.setContactPhone(phone);
        c.setContactEmail(email);
        if (store.findCustomerByVat(c.getVatNumber()).isPresent()) {
            throw new BusinessRuleException("Υπάρχει ήδη πελάτης με ΑΦΜ " + c.getVatNumber());
        }
        if (store.findCustomer(c.getCustomerCode()).isPresent()) {
            throw new BusinessRuleException("Υπάρχει ήδη πελάτης με κωδικό " + c.getCustomerCode());
        }
        return store.add(c);
    }

    public User addUser(User by, String username, String fullName, String password, User.Role role) {
        requireRole(by, User.Role.ADMIN);
        if (store.findUser(username).isPresent()) {
            throw new BusinessRuleException("Υπάρχει ήδη χρήστης " + username);
        }
        return store.add(new User(username, fullName, password, role));
    }

    public void setUserActive(User by, User target, boolean active) {
        requireRole(by, User.Role.ADMIN);
        if (target == by && !active) {
            throw new BusinessRuleException("Δεν μπορείτε να απενεργοποιήσετε τον εαυτό σας");
        }
        if (active) {
            target.activate();
        } else {
            target.deactivate();
        }
    }

    public StoragePosition addPosition(User by, String code, Zone zone) {
        requireRole(by, User.Role.ADMIN);
        if (store.findPosition(code).isPresent()) {
            throw new BusinessRuleException("Υπάρχει ήδη θέση " + code);
        }
        return store.add(new StoragePosition(code, zone));
    }

    public Truck addTruck(User by, String plate, TruckType type, double capacity) {
        requireRole(by, User.Role.ADMIN);
        if (store.findTruck(plate).isPresent()) {
            throw new BusinessRuleException("Υπάρχει ήδη φορτηγό " + plate);
        }
        return store.add(new Truck(plate, type, capacity));
    }
}
