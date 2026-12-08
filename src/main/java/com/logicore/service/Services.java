package com.logicore.service;

import java.time.Clock;

/**
 * Όλα τα services της εφαρμογής μαζί, πάνω στα ίδια δεδομένα.
 * Το χρησιμοποιούν και η κονσόλα και το Swing GUI, ώστε οι κανόνες να είναι σε ένα σημείο.
 */
public class Services {

    private final DataStore store;
    private final AuthService auth;
    private final MasterDataService masterData;
    private final ReceiptService receipts;
    private final OrderService orders;
    private final PalletDayCalculator palletDays;

    public Services(DataStore store) {
        this(store, Clock.systemDefaultZone());
    }

    public Services(DataStore store, Clock clock) {
        this.store = store;
        this.auth = new AuthService(store);
        this.masterData = new MasterDataService(store);
        this.receipts = new ReceiptService(store, clock);
        this.orders = new OrderService(store, clock);
        this.palletDays = new PalletDayCalculator(store);
    }

    public DataStore store() {
        return store;
    }

    public AuthService auth() {
        return auth;
    }

    public MasterDataService masterData() {
        return masterData;
    }

    public ReceiptService receipts() {
        return receipts;
    }

    public OrderService orders() {
        return orders;
    }

    public PalletDayCalculator palletDays() {
        return palletDays;
    }
}
