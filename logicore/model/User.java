package com.logicore.model;

/**
 * Χρήστης της εφαρμογής — υποκλάση της LEmployee (πίνακας l_employees).
 */
public class User extends LEmployee {

    public enum Role {
        ADMIN("Διαχειριστής", "Admin"),
        CLERK("Υπάλληλος καταχώρισης", "Υπάλληλος"),
        WAREHOUSE("Αποθηκάριος", "Αποθηκάριος"),
        MANAGER("Διευθυντής", "Διευθυντής");

        private final String label;
        private final String dbCode;

        Role(String label, String dbCode) {
            this.label = label;
            this.dbCode = dbCode;
        }

        public String getLabel() {
            return label;
        }

        public String getDbCode() {
            return dbCode;
        }
    }

    private String username;
    private String password;
    private Role role; // συγχρονίζεται αυτόματα με το empCode
    private boolean active = true;

    public User() {
    }

  public User(String username, String fullName, String password, Role role) {
    super(0, requireRole(role).getDbCode(), requireText(fullName, "Ονοματεπώνυμο", 100));
    this.role = role;
    setUsername(username);
    setPassword(password);
}
    // --- Σύνδεση με τα πεδία της LEmployee ---

    public Integer getUserId() {
        return getEmpId();
    }

    public void setUserId(Integer userId) {
        setEmpId(userId != null ? userId : 0);
    }

    public String getFullName() {
        return getEmpName();
    }

    public void setFullName(String fullName) {
        setEmpName(requireText(fullName, "Ονοματεπώνυμο", 100));
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        if (role == null) {
            throw new IllegalArgumentException("Ο χρήστης πρέπει να έχει ρόλο");
        }
        this.role = role;
        setEmpCode(role.getDbCode()); // ενημερώνει αυτόματα το emp_code της βάσης
    }

    // --- Υπόλοιπα πεδία του User ---

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = requireText(username, "Όνομα χρήστη", 50);
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = requireText(password, "Κωδικός", 255);
    }

    public boolean checkPassword(String typedPassword) {
        return password != null && password.equals(typedPassword);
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

    private static String requireText(String value, String field, int maxLen) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + ": είναι υποχρεωτικό");
        }
        String v = value.trim();
        if (v.length() > maxLen) {
            throw new IllegalArgumentException(field + ": έως " + maxLen + " χαρακτήρες");
        }
        return v;
    }
    private static Role requireRole(Role role) {
        if (role == null) {
            throw new IllegalArgumentException("Ο χρήστης πρέπει να έχει ρόλο");
        }
        return role;
    }
}