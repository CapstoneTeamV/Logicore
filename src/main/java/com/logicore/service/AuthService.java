package com.logicore.service;

import com.logicore.model.User;
import java.util.Arrays;

/** Σύνδεση και έλεγχος δικαιωμάτων. Ο έλεγχος γίνεται στα services, όχι μόνο στο μενού (Π1.3). */
public class AuthService {

    private final DataStore store;

    public AuthService(DataStore store) {
        this.store = store;
    }

    /**
     * Σύνδεση με username και κωδικό. Ανενεργός χρήστης δεν συνδέεται (Π1.5).
     *
     * @throws BusinessRuleException αν τα στοιχεία είναι λάθος
     */
    public User login(String username, String password) {
        User u = store.findUser(username == null ? "" : username)
                .orElseThrow(() -> new BusinessRuleException("Λάθος όνομα χρήστη ή κωδικός"));
        if (!u.checkPassword(password)) {
            throw new BusinessRuleException("Λάθος όνομα χρήστη ή κωδικός");
        }
        if (!u.isActive()) {
            throw new BusinessRuleException("Ο λογαριασμός είναι απενεργοποιημένος");
        }
        return u;
    }

    /** Πετά εξαίρεση αν ο χρήστης δεν έχει κανέναν από τους ρόλους. */
    public static void requireRole(User user, User.Role... allowed) {
        if (user == null || Arrays.stream(allowed).noneMatch(user::hasRole)) {
            StringBuilder names = new StringBuilder();
            for (User.Role r : allowed) {
                names.append(names.length() == 0 ? "" : " ή ").append(r.getLabel());
            }
            throw new BusinessRuleException("Η ενέργεια επιτρέπεται μόνο σε: " + names);
        }
    }
}
