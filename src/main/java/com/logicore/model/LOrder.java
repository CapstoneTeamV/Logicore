package com.logicore.model;

import java.time.LocalDate;

/**
 * Παραγγελία εξαγωγής, αντιστοιχεί στον πίνακα l_order (κλάση του Σταμάτη).
 * Κρατά μόνο αριθμούς (ids) για κατάσταση, προϊόν, φορτηγό, θέση και υπάλληλο, όχι αντικείμενα.
 * Δεν κάνει δικούς της ελέγχους: οι κανόνες του demo (ποσότητα, μεταβάσεις κατάστασης) είναι στη Main.
 */
public class LOrder {
    private int ordId;   // αύξων αριθμός (στο demo: θέση στη λίστα ORDERS)
    private String ordCode;   // κωδικός παραγγελίας, π.χ. ORD-1
    private LocalDate ordOutputDate = LocalDate.now();   // ημερομηνία εξαγωγής, προεπιλογή σήμερα
    private int ordQuantity;   // ποσότητα
    private int ordStatusId;   // κατάσταση 1-5, ίδια με τον πίνακα l_orderstatus
    private int ordItemId;   // ποιο προϊόν
    private int ordTruckId;   // id φορτηγού, 0 = δεν έχει ανατεθεί ακόμη
    private int ordLocId;   // θέση αποθήκης
    private int ordEmpId;   // id του υπαλλήλου που την καταχώρισε

    // Κενός constructor: το demo τον χρησιμοποιεί και γεμίζει τα πεδία με setters.
    public LOrder() {
    }

    // Constructor με όλα τα πεδία (δεν χρησιμοποιείται στο demo).
    public LOrder(int ordId, String ordCode, LocalDate ordOutputDate, int ordQuantity,
                  int ordStatusId, int ordItemId, int ordTruckId, int ordLocId,
                  int ordEmpId) {
        this.ordId = ordId;
        setOrdCode(ordCode);
        this.ordOutputDate=ordOutputDate;
        this.ordQuantity = ordQuantity;
        this.ordStatusId = ordStatusId;
        this.ordItemId = ordItemId;
        this.ordTruckId = ordTruckId;
        this.ordLocId = ordLocId;
        this.ordEmpId = ordEmpId;
    }



  // Order ID
  public int getOrdId() {
    return ordId;
}

    public void setOrdId(int ordId) {
        this.ordId = ordId;
    }
    // Order Code
    public String getOrdCode() {
        return ordCode;
    }

    // Αν δοθεί κενός κωδικός, φτιάχνει αυτόματο με την τρέχουσα ώρα.
    public void setOrdCode(String ordCode) {
        if (ordCode == null || ordCode.trim().isEmpty()) {
            this.ordCode = "ORD" + System.currentTimeMillis();
        } else {
            this.ordCode = ordCode;
        }
    }

    // Output date
    public LocalDate getOrdOutputDate() {
        return ordOutputDate;
    }

    // Αν δοθεί null, βάζει τη σημερινή ημερομηνία.
    public void setOrdOutputDate(LocalDate ordOutputDate) {
        if (ordOutputDate == null) {
            this.ordOutputDate = LocalDate.now();
        } else {
            this.ordOutputDate = ordOutputDate;
        }
    }

    // Quantity
    public int getOrdQuantity() {
        return ordQuantity;
    }

    public void setOrdQuantity(int ordQuantity) {
        this.ordQuantity = ordQuantity;
    }

    // Status ID
    public int getOrdStatusId() {
        return ordStatusId;
    }

    // Δέχεται οποιονδήποτε αριθμό: τις επιτρεπτές μεταβάσεις τις ελέγχει η Main.changeStatus().
    public void setOrdStatusId(int ordStatusId) {
        this.ordStatusId = ordStatusId;
    }

    // Item ID
    public int getOrdItemId() {
        return ordItemId;
    }

    public void setOrdItemId(int ordItemId) {
        this.ordItemId = ordItemId;
    }

    // Truck ID
    public int getOrdTruckId() {
        return ordTruckId;
    }

    // Στο demo το γράφει η Main.assignTruck() με το id του φορτηγού.
    public void setOrdTruckId(int ordTruckId) {
        this.ordTruckId = ordTruckId;
    }

    // Location ID
    public int getOrdLocId() {
        return ordLocId;
    }

    public void setOrdLocId(int ordLocId) {
        this.ordLocId = ordLocId;
    }

    // Employee ID
    public int getOrdEmpId() {
        return ordEmpId;
    }

    // Στο demo το γράφει η Main.createOrder() με το id του χρήστη.
    public void setOrdEmpId(int ordEmpId) {
        this.ordEmpId = ordEmpId;
    }

    // Όλα τα πεδία σε ένα κείμενο, χρήσιμο για εκτύπωση ή debug.
    @Override
    public String toString() {
        return "LOrder{ordId=" + ordId
                + ", ordCode='" + ordCode + "'"
                + ", ordOutputDate=" + ordOutputDate
                + ", ordQuantity=" + ordQuantity
                + ", ordStatusId=" + ordStatusId
                + ", ordItemId=" + ordItemId
                + ", ordTruckId=" + ordTruckId
                + ", ordLocId=" + ordLocId
                + ", ordEmpId=" + ordEmpId + '}';
    }
}
