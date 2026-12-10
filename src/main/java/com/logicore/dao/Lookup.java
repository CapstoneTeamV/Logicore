package com.logicore.dao;

import com.logicore.model.Customer;
import com.logicore.model.CustomerOrder;
import com.logicore.model.Pallet;
import com.logicore.model.Receipt;
import com.logicore.model.StoragePosition;
import com.logicore.model.Truck;
import com.logicore.model.User;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

/**
 * Τα αντικείμενα που έχουν ήδη φορτωθεί, ανά id. Με αυτά οι DAO μετατρέπουν τα foreign keys
 * (π.χ. customer_id) στα αντίστοιχα αντικείμενα της Java (π.χ. Customer).
 */
class Lookup {

    final Map<Integer, User> users = new HashMap<>();
    final Map<Integer, Customer> customers = new HashMap<>();
    final Map<Integer, StoragePosition> positions = new HashMap<>();
    final Map<Integer, Truck> trucks = new HashMap<>();
    final Map<Integer, Receipt> receipts = new HashMap<>();
    final Map<Integer, CustomerOrder> orders = new HashMap<>();
    final Map<String, Pallet> pallets = new HashMap<>();

    static String palletKey(int customerId, String palletCode) {
        return customerId + "/" + palletCode;
    }

    static <T> T get(Map<Integer, T> map, Integer id, String what) throws SQLException {
        if (id == null) {
            return null;
        }
        T value = map.get(id);
        if (value == null) {
            throw new SQLException("Δεν βρέθηκε " + what + " με id " + id);
        }
        return value;
    }

    Pallet pallet(int customerId, String palletCode) throws SQLException {
        Pallet p = pallets.get(palletKey(customerId, palletCode));
        if (p == null) {
            throw new SQLException("Δεν βρέθηκε παλέτα " + palletKey(customerId, palletCode));
        }
        return p;
    }
}
