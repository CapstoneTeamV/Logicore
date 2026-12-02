package com.logicore.model;

/**
 * Φορτηγό: το όχημα που εκτελεί τις αποστολές.
 */
public class Truck {

    private Integer truckId;     // κωδικος του φορτηγού
    private String plate;   // πινακίδα, π.χ. ΙΚΥ-1234 (στο demo η Main ψάχνει με αυτήν, findTruck)
    private String truckType;   // SMALL ή LARGE
    private double capacity;    // χωρητικότητα σε ισοδύναμα Standard

    // Νέο φορτηγό χωρίς id. Το truckId το δίνει αργότερα η Main.addTruck().
    public Truck(String plate, String truckType, double capacity) {
        this.plate = plate;
        this.truckType = truckType;
        this.capacity = capacity;
    }
    // getters και setters 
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
        this.plate = plate;
    }

    public String getTruckType() {
        return truckType;
    }

    public void setTruckType(String truckType) {
        this.truckType = truckType;
    }

    public double getCapacity() {
        return capacity;
    }

    public void setCapacity(double capacity) {
        this.capacity = capacity;
    }
}