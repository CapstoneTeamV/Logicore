package com.logicore.model;

import static com.logicore.util.Validation.requireNonNull;
import static com.logicore.util.Validation.requireText;

/**
 * Φορτηγό (Τ19): πινακίδα, τύπος (2 μεγέθη) και χωρητικότητα σε ισοδύναμα standard
 * (1 half = ½ θέση). Η χωρητικότητα είναι απλό πεδίο (Ε2), γι' αυτό δεν υπάρχει
 * πια χωριστή κλάση TruckPosition.
 */
public class Truck {

    private Integer truckId;
    private String plate;          // πινακίδα, π.χ. ΙΚΥ-1234
    private TruckType truckType;
    private double capacity;       // θέσεις σε ισοδύναμα standard
    private boolean active = true;

    public Truck() {
    }

    public Truck(String plate, TruckType truckType, double capacity) {
        setPlate(plate);
        setTruckType(truckType);
        setCapacity(capacity);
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
        this.plate = requireText(plate, "Πινακίδα", 15).toUpperCase();
    }

    public TruckType getTruckType() {
        return truckType;
    }

    public void setTruckType(TruckType truckType) {
        this.truckType = requireNonNull(truckType, "Τύπος φορτηγού");
    }

    public double getCapacity() {
        return capacity;
    }

    public void setCapacity(double capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Η χωρητικότητα πρέπει να είναι πάνω από 0");
        }
        this.capacity = capacity;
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
        return plate + " " + truckType.getLabel() + ", " + capacity + " θέσεις";
    }
}
