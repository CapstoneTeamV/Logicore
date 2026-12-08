package com.logicore.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.logicore.model.Customer;
import com.logicore.model.MovementKind;
import com.logicore.model.Pallet;
import com.logicore.model.PalletMovement;
import com.logicore.model.PalletType;
import com.logicore.model.User;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import org.junit.jupiter.api.Test;

/** Παλετοημέρες από τις κινήσεις (Τ25, Τ25α, Τ26, Τ27). */
class PalletDayCalculatorTest {

    private final DataStore store = DemoData.create();
    private final Customer home = store.findCustomer("HOMEMARKT").orElseThrow();
    private final User w = store.findUser("warehouse").orElseThrow();
    private final PalletDayCalculator calc = new PalletDayCalculator(store);

    private void move(Pallet p, MovementKind k, int month, int day) {
        store.add(new PalletMovement(p, k, LocalDateTime.of(2026, month, day, 10, 0), w));
    }

    @Test
    void entryAndExitDaysBothCount() {
        Pallet p = store.add(new Pallet(home, "P00001", PalletType.STANDARD, false, false));
        move(p, MovementKind.IN, 11, 1);
        move(p, MovementKind.OUT, 11, 10);
        assertEquals(10, calc.daysInWarehouse(p, LocalDate.of(2026, 12, 31)).size());
    }

    @Test
    void returnOnSameDayIsNotCountedTwice() {
        Pallet p = store.add(new Pallet(home, "P00001", PalletType.HALF, false, false));
        move(p, MovementKind.IN, 11, 1);
        move(p, MovementKind.OUT, 11, 10);
        move(p, MovementKind.RETURN, 11, 10);
        move(p, MovementKind.OUT, 11, 12);
        assertEquals(12, calc.daysInWarehouse(p, LocalDate.of(2026, 12, 31)).size());
    }

    @Test
    void groupedByMonthAndType() {
        Pallet st = store.add(new Pallet(home, "P00001", PalletType.STANDARD, false, false));
        Pallet half = store.add(new Pallet(home, "P00002", PalletType.HALF, false, false));
        move(st, MovementKind.IN, 11, 29);
        move(half, MovementKind.IN, 12, 1);
        var result = calc.byMonth(home, LocalDate.of(2026, 12, 3));
        assertEquals(2, result.get(YearMonth.of(2026, 11)).get(PalletType.STANDARD));
        assertEquals(3, result.get(YearMonth.of(2026, 12)).get(PalletType.STANDARD));
        assertEquals(3, result.get(YearMonth.of(2026, 12)).get(PalletType.HALF));
    }
}
