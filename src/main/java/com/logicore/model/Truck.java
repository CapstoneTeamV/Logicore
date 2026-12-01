package com.logicore.model;

/** Φορτηγό που εκτελεί τις αποστολές, αντιστοιχεί στον πίνακα l_truck. */
public class Truck {

    /** Μέγεθος φορτηγού. */
    public enum Type {
        SMALL("Μικρό"),
        LARGE("Μεγάλο");

        private final String label;

        Type(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }
    }

    private Integer truckId;        // null μέχρι να αποθηκευτεί
    private String  plate;          // πινακίδα, μοναδική
    private Type    type;
    private boolean active = true;

    public Truck() {
    }

    public Truck(String plate, Type type) {
        this.plate = checkPlate(plate);
        this.type = checkType(type);
    }

    public Integer getTruckId() {
        return truckId;
    }

    public void setTruckId(Integer truckId) {
        this.truckId = truckId;
    }

    public String getPlate() {
        return plate;
    }

    public void setPlate(String plate) {
        this.plate = checkPlate(plate);
    }

    public Type getType() {
        return type;
    }

    public void setType(Type type) {
        this.type = checkType(type);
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
        return plate + " (" + type.getLabel() + ")";
    }

    // --- βοηθητικοί έλεγχοι ---

    private static String checkPlate(String plate) {
        if (plate == null || plate.isBlank()) {
            throw new IllegalArgumentException("Πινακίδα: είναι υποχρεωτική");
        }
        return plate.trim().toUpperCase();
    }

    private static Type checkType(Type type) {
        if (type == null) {
            throw new IllegalArgumentException("Το φορτηγό πρέπει να έχει τύπο");
        }
        return type;
    }
}
