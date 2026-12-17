package com.logicore.model;

import static com.logicore.util.Validation.optionalText;
import static com.logicore.util.Validation.requireDigits;
import static com.logicore.util.Validation.requireText;

/**
 * Πελάτης (αποθέτης) της αποθήκης (Τ1). Ο ιδιοκτήτης των παλετών.
 * Δεν έχει σημαίες ειδικής διαχείρισης: αυτές ανήκουν στην παλέτα (Τ10).
 *
 * <p>Οι παλέτες, οι παραλαβές και οι παραγγελίες δείχνουν προς τον πελάτη
 * (π.χ. {@code pallet.getCustomer()}), ο πελάτης δεν κρατά λίστες τους.
 */
public class Customer {

    private Integer customerId;     // null μέχρι να αποθηκευτεί
    private Integer customerCode;   // αριθμός που δίνει το σύστημα, π.χ. 1001
    private String  name;           // επωνυμία
    private String  vatNumber;      // ΑΦΜ, String για να κρατάει τα αρχικά 0
    private String  contactPhone;
    private String  contactEmail;
    private boolean active = true;

    // για τον DAO, που γεμίζει τα πεδία από το ResultSet
    public Customer() {
    }

    // μόνο τα υποχρεωτικά πεδία, τα υπόλοιπα με setters.
    // Ο κωδικός δεν δίνεται από τον χρήστη: τον αναθέτει το σύστημα κατά την αποθήκευση (Π1.7).
    public Customer(String name, String vatNumber) {
        setName(name);
        setVatNumber(vatNumber);
    }

    public Integer getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Integer customerId) {
        this.customerId = customerId;
    }

    /** Ο αριθμητικός κωδικός του πελάτη. null μέχρι να αποθηκευτεί. */
    public Integer getCustomerCode() {
        return customerCode;
    }

    public void setCustomerCode(Integer customerCode) {
        if (customerCode == null || customerCode <= 0) {
            throw new IllegalArgumentException("Κωδικός πελάτη: θετικός αριθμός");
        }
        this.customerCode = customerCode;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = requireText(name, "Επωνυμία", 150);
    }

    public String getVatNumber() {
        return vatNumber;
    }

    // ίδιος κανόνας με το CHECK του vat_number: ακριβώς 9 ψηφία
    public void setVatNumber(String vatNumber) {
        this.vatNumber = requireDigits(vatNumber, "ΑΦΜ", 9);
    }

    public String getContactPhone() {
        return contactPhone;
    }

    public void setContactPhone(String contactPhone) {
        this.contactPhone = optionalText(contactPhone, "Τηλέφωνο", 20);
    }

    public String getContactEmail() {
        return contactEmail;
    }

    public void setContactEmail(String contactEmail) {
        String email = optionalText(contactEmail, "Email", 100);
        if (email != null && !email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new IllegalArgumentException("Μη έγκυρο email: " + email);
        }
        this.contactEmail = email;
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
        return customerCode + " - " + name;
    }
}
