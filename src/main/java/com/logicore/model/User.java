package com.logicore.model;

import static com.logicore.util.Validation.requireNonNull;
import static com.logicore.util.Validation.requireText;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Χρήστης της εφαρμογής: εργαζόμενος της LogiCore με λογαριασμό και ρόλο (Τ23).
 * Ο κωδικός κρατιέται μόνο ως hash με salt (Π1.2), ποτέ ως απλό κείμενο.
 */
public class User {

    /** Ρόλος χρήστη (Τ23). */
    public enum Role {
        CLERK("Υπάλληλος καταχώρισης"),
        WAREHOUSE("Αποθηκάριος"),
        ADMIN("Διαχειριστής"),
        MANAGER("Διευθυντής");

        private final String label;   // ό,τι δείχνουμε στις οθόνες

        Role(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    private static final SecureRandom RANDOM = new SecureRandom();

    private Integer userId;         // null μέχρι να αποθηκευτεί
    private String  username;       // για τη σύνδεση, μοναδικό
    private String  fullName;
    private String  passwordHash;   // "salt:hash" σε Base64 (στήλη password_hash)
    private Role    role;
    private boolean active = true;

    public User() {
    }

    // μόνο τα υποχρεωτικά πεδία, τα υπόλοιπα με setters
    public User(String username, String fullName, String password, Role role) {
        setUsername(username);
        setFullName(fullName);
        setPassword(password);
        setRole(role);
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = requireText(username, "Όνομα χρήστη", 50);
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = requireText(fullName, "Ονοματεπώνυμο", 100);
    }

    /** Για τον DAO: το hash όπως είναι αποθηκευμένο. */
    public String getPasswordHash() {
        return passwordHash;
    }

    /** Για τον DAO: φορτώνει hash από τη βάση χωρίς να το ξαναυπολογίσει. */
    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    /** Αλλάζει τον κωδικό: κρατά νέο salt και το hash, όχι τον ίδιο τον κωδικό. */
    public void setPassword(String password) {
        String plain = requireText(password, "Κωδικός", 255);
        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);
        String saltText = Base64.getEncoder().encodeToString(salt);
        this.passwordHash = saltText + ":" + hash(saltText, plain);
    }

    /** Στη σύνδεση: true αν ο κωδικός που έγραψε ο χρήστης ταιριάζει. */
    public boolean checkPassword(String typedPassword) {
        if (passwordHash == null || typedPassword == null) {
            return false;
        }
        String[] parts = passwordHash.split(":", 2);
        return parts.length == 2 && MessageDigest.isEqual(
                parts[1].getBytes(StandardCharsets.UTF_8),
                hash(parts[0], typedPassword).getBytes(StandardCharsets.UTF_8));
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = requireNonNull(role, "Ρόλος");
    }

    public boolean hasRole(Role r) {
        return role == r;
    }

    public boolean isActive() {
        return active;
    }

    public void deactivate() {
        this.active = false;
    }

    public void activate() {
        this.active = true;
    }

    @Override
    public String toString() {
        return fullName + " (" + role.getLabel() + ")";
    }

    private static String hash(String salt, String plain) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(salt.getBytes(StandardCharsets.UTF_8));
            byte[] digest = md.digest(plain.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Δεν υπάρχει SHA-256", e);
        }
    }
}
