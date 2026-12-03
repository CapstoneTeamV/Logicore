package com.logicore.model;

public package com.logicore.model;

public class Pallet {

    // Μοναδικός κωδικός αναγνώρισης της παλέτας.
    private String palletId;

    // Τύπος παλέτας: EURO_PALLET ή HALF_PALLET
    private String palletType;

    // Constructor για τη δημιουργία νέας παλέτας
    public Pallet(String palletId, String palletType) {
        setPalletId(palletId);
        setPalletType(palletType);
    }

    // Επιστρέφει τον κωδικό της παλέτας
    public String getPalletId() {
        return palletId;
    }

    // Ορίζει τον κωδικό και ελέγχει ότι δεν είναι κενός
    public void setPalletId(String palletId) {
        if (palletId == null || palletId.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Ο κωδικός της παλέτας δεν μπορεί να είναι κενός."
            );
        }
        this.palletId = palletId.trim();
    }

    // Επιστρέφει τον τύπο της παλέτας
    public String getPalletType() {
        return palletType;
    }

    // Ορίζει τον τύπο παλέτας με επιλογή A ή B
    public void setPalletType(String palletTypeChoice) {
        if (palletTypeChoice == null) {
            throw new IllegalArgumentException("Δώστε σωστή τιμή A ή B.");
        }
        String choice = palletTypeChoice.trim().toUpperCase();

        if (choice.equals("A") || choice.equals("Α")) {
            this.palletType = "EURO_PALLET";
        } else if (choice.equals("B") || choice.equals("Β")) {
            this.palletType = "HALF_PALLET";
        } else {
            throw new IllegalArgumentException(
                "Μη έγκυρος τύπος παλέτας. Δώστε A ή B."
            );
        }
    }

    // Επιστρέφει τα στοιχεία της παλέτας
    @Override
    public String toString() {
        return "Pallet ID: " + palletId
                + " | Pallet Type: " + palletType;
    }
}
 {
    
}
