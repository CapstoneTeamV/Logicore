package com.logicore.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** Κανόνες που ζουν μέσα στις ίδιες τις κλάσεις του μοντέλου. */
class ModelRulesTest {

    private final Customer home = new Customer("Home Markt", "094000001");
    private final Customer other = new Customer("Electro", "094000002");

    ModelRulesTest() {
        home.setCustomerCode(1001);
        other.setCustomerCode(1002);
    }

    @Test
    void palletKeyIsCustomerPlusCode() {
        Pallet a = new Pallet(home, "P00001", PalletType.STANDARD, false, false);
        Pallet b = new Pallet(home, "P00001", PalletType.HALF, true, false);
        Pallet c = new Pallet(other, "P00001", PalletType.STANDARD, false, false);
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a, c);   // ίδιος κωδικός, άλλος πελάτης: χωρίς σύγκρουση (Τ7)
    }

    @Test
    void adrPalletGoesOnlyToAdrZone() {
        Pallet adr = new Pallet(home, "P1", PalletType.HALF, true, false);
        StoragePosition half = new StoragePosition("HF-001", Zone.HALF);
        StoragePosition adrPos = new StoragePosition("AD-001", Zone.ADR);
        assertThrows(IllegalStateException.class, () -> half.assignPallet(adr));
        adrPos.assignPallet(adr);
        assertEquals(adrPos, adr.getPosition());
    }

    @Test
    void releaseUpdatesBothSides() {
        Pallet p = new Pallet(home, "P1", PalletType.STANDARD, false, false);
        StoragePosition pos = new StoragePosition("ST-001", Zone.STANDARD);
        pos.assignPallet(p);
        assertFalse(pos.isAvailable());
        pos.release();
        assertTrue(pos.isAvailable());
        assertNull(p.getPosition());
    }

    @Test
    void orderStatusTransitionsFollowTheDecisions() {
        assertTrue(OrderStatus.REGISTERED.canMoveTo(OrderStatus.IN_PROCESS));
        assertFalse(OrderStatus.REGISTERED.canMoveTo(OrderStatus.CHECKED));
        assertTrue(OrderStatus.CHECKED.canMoveTo(OrderStatus.CANCELLED));
        assertFalse(OrderStatus.LOADED.canMoveTo(OrderStatus.CANCELLED));
        assertTrue(OrderStatus.NOT_DELIVERED.canMoveTo(OrderStatus.IN_PROCESS));
        assertTrue(OrderStatus.DELIVERED.nextAllowed().isEmpty());
        assertEquals(User.Role.CLERK, OrderStatus.DELIVERED.requiredRole());
        assertEquals(User.Role.WAREHOUSE, OrderStatus.CANCELLED.requiredRole());
    }

    @Test
    void postalCodeMustHaveFiveDigits() {
        User u = new User("maria", "Μαρία", "1234", User.Role.CLERK);
        assertThrows(IllegalArgumentException.class,
                () -> new CustomerOrder("ORD-1", home, "5462", "Οδός 1", java.time.LocalDate.now(), u));
    }

    @Test
    void passwordIsNotStoredInPlainText() {
        User u = new User("maria", "Μαρία", "1234", User.Role.CLERK);
        assertFalse(u.getPasswordHash().contains("1234"));
        assertTrue(u.checkPassword("1234"));
    }
}
