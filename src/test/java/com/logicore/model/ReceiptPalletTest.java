package com.logicore.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class ReceiptPalletTest {

    private final Customer customer = new Customer("HOMEMARKT", "Home Markt", "094000001");
    private final User storekeeper = new User("store", "Αποθηκάριος", "1234", User.Role.WAREHOUSE);

    @Test
    void receiveWithPallets() {
        Receipt r = new Receipt("RCT-1", customer, storekeeper);
        r.addPallet(new Pallet("P-1", customer, Pallet.Type.EURO, LocalDate.of(2026, 11, 1)));
        r.receive(storekeeper);
        assertEquals(Receipt.Status.RECEIVED, r.getStatus());
        assertEquals(1, r.getPallets().size());
        assertThrows(IllegalStateException.class, r::cancel);
    }

    @Test
    void cannotReceiveEmptyReceipt() {
        Receipt r = new Receipt("RCT-1", customer, storekeeper);
        assertThrows(IllegalStateException.class, () -> r.receive(storekeeper));
    }

    @Test
    void palletDaysAndExit() {
        Pallet p = new Pallet("P-1", customer, Pallet.Type.EURO, LocalDate.of(2026, 11, 1));
        assertEquals(30, p.palletDays(LocalDate.of(2026, 11, 30)));
        assertThrows(IllegalArgumentException.class, () -> p.exit(LocalDate.of(2026, 10, 1)));
        p.exit(LocalDate.of(2026, 11, 10));
        assertEquals(Pallet.Status.SHIPPED, p.getStatus());
        assertEquals(10, p.palletDays(LocalDate.of(2026, 12, 31)));
    }

    @Test
    void outMovementNeedsOrder() {
        Pallet p = new Pallet("P-1", customer, Pallet.Type.EURO, LocalDate.of(2026, 11, 1));
        assertThrows(IllegalArgumentException.class,
                () -> new PalletMovement(p, PalletMovement.Kind.OUT, null, storekeeper));
    }
}
