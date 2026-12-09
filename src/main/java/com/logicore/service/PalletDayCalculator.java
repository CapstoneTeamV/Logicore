package com.logicore.service;

import com.logicore.model.Customer;
import com.logicore.model.MovementKind;
import com.logicore.model.Pallet;
import com.logicore.model.PalletMovement;
import com.logicore.model.PalletType;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * Μετρητής παλετοημερών (Τ25–Τ27). Υπολογίζεται από τις κινήσεις και δεν αποθηκεύεται.
 * Μετρούν η ημέρα εισόδου και η ημέρα εξόδου. Μετά από επιστροφή η μέτρηση ξαναρχίζει
 * και καμία ημέρα δεν μετρά διπλή (Τ25α).
 */
public class PalletDayCalculator {

    private final DataStore store;

    public PalletDayCalculator(DataStore store) {
        this.store = store;
    }

    /** Οι ημέρες που η παλέτα ήταν στην αποθήκη, ως το {@code today} αν είναι ακόμη μέσα. */
    public Set<LocalDate> daysInWarehouse(Pallet pallet, LocalDate today) {
        Set<LocalDate> days = new HashSet<>();
        LocalDate start = null;
        List<PalletMovement> list = store.movementsOf(pallet);
        list.sort((a, b) -> a.getMovedAt().compareTo(b.getMovedAt()));
        for (PalletMovement m : list) {
            LocalDate d = m.getMovedAt().toLocalDate();
            if (m.getKind() == MovementKind.OUT) {
                if (start != null) {
                    addRange(days, start, d);
                }
                start = null;
            } else if (start == null) {   // IN ή RETURN
                start = d;
            }
        }
        if (start != null) {
            addRange(days, start, today);
        }
        return days;
    }

    /** Παλετοημέρες του πελάτη ανά μήνα και ανά τύπο παλέτας (Τ27). */
    public Map<YearMonth, Map<PalletType, Integer>> byMonth(Customer customer, LocalDate today) {
        Map<YearMonth, Map<PalletType, Integer>> result = new TreeMap<>();
        for (Pallet p : store.palletsOf(customer)) {
            for (LocalDate d : daysInWarehouse(p, today)) {
                result.computeIfAbsent(YearMonth.from(d), k -> new EnumMap<>(PalletType.class))
                        .merge(p.getPalletType(), 1, Integer::sum);
            }
        }
        return result;
    }

    private static void addRange(Set<LocalDate> days, LocalDate from, LocalDate to) {
        for (LocalDate d = from; !d.isAfter(to); d = d.plusDays(1)) {
            days.add(d);
        }
    }
}
