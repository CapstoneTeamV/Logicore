package com.logicore.service;

import static com.logicore.service.AuthService.requireRole;

import com.logicore.model.Customer;
import com.logicore.model.MovementKind;
import com.logicore.model.Pallet;
import com.logicore.model.PalletMovement;
import com.logicore.model.Receipt;
import com.logicore.model.ReceiptStatus;
import com.logicore.model.StoragePosition;
import com.logicore.model.User;
import com.logicore.model.Zone;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Παραλαβές: αναγγελία και ακύρωση από τον Υπάλληλο, παραλαβή από τον Αποθηκάριο (Τ17, Τ18, Τ23).
 * Στην παραλαβή κάθε παλέτα παίρνει κωδικό (Τ7), θέση στη σωστή ζώνη (Τ13) και κίνηση εισόδου (Τ24).
 */
public class ReceiptService {

    private final DataStore store;
    private final Clock clock;

    public ReceiptService(DataStore store, Clock clock) {
        this.store = store;
        this.clock = clock;
    }

    public Receipt announce(User by, Customer customer, int expectedPallets) {
        requireRole(by, User.Role.CLERK);
        if (!customer.isActive()) {
            throw new BusinessRuleException("Ο πελάτης " + customer.getCustomerCode() + " είναι ανενεργός");
        }
        String code = String.format("RCT-%04d", store.getReceipts().size() + 1);
        return store.add(new Receipt(code, customer, expectedPallets, by));
    }

    public void cancel(User by, Receipt receipt) {
        requireRole(by, User.Role.CLERK);
        store.transaction(() -> {
            receipt.cancel();
            store.update(receipt);
        });
    }

    /**
     * Παραλαβή των παλετών που ήρθαν. Ελέγχει πρώτα ότι υπάρχουν αρκετές ελεύθερες θέσεις
     * σε κάθε ζώνη, ώστε να μη μείνει η παραλαβή μισή.
     *
     * @return οι παλέτες που καταχωρίστηκαν, με τη θέση τους
     */
    public List<Pallet> receive(User by, Receipt receipt, List<PalletSpec> specs) {
        requireRole(by, User.Role.WAREHOUSE);
        if (specs == null || specs.isEmpty()) {
            throw new BusinessRuleException("Δώστε τουλάχιστον μία παλέτα");
        }
        if (receipt.getStatus() != ReceiptStatus.ANNOUNCED) {
            throw new BusinessRuleException("Η παραλαβή " + receipt.getReceiptCode() + " είναι "
                    + receipt.getStatus().getLabel());
        }
        Customer customer = receipt.getCustomer();
        int next = store.palletsOf(customer).size() + 1;
        List<Pallet> created = new ArrayList<>();
        for (PalletSpec s : specs) {
            created.add(new Pallet(customer, String.format("P%05d", next++), s.type(), s.adr(), s.fragile()));
        }
        checkFreePositions(created);

        // όλα μαζί σε μία συναλλαγή: παλέτες, θέσεις, κινήσεις εισόδου και κατάσταση παραλαβής
        store.transaction(() -> {
            LocalDateTime now = LocalDateTime.now(clock);
            for (Pallet p : created) {
                StoragePosition pos = store.firstFreePosition(Zone.forPallet(p)).orElseThrow();
                pos.assignPallet(p);
                receipt.addPallet(p);
                store.add(p);
                PalletMovement m = new PalletMovement(p, MovementKind.IN, now, by);
                m.setReceipt(receipt);
                store.add(m);
            }
            receipt.markReceived(by);
            store.update(receipt);
        });
        return created;
    }

    /** Ελέγχει ότι κάθε ζώνη έχει αρκετές ελεύθερες θέσεις για τις παλέτες. */
    void checkFreePositions(List<Pallet> list) {
        Map<Zone, Integer> needed = new EnumMap<>(Zone.class);
        for (Pallet p : list) {
            needed.merge(Zone.forPallet(p), 1, Integer::sum);
        }
        for (Map.Entry<Zone, Integer> e : needed.entrySet()) {
            long free = store.freePositions(e.getKey());
            if (free < e.getValue()) {
                throw new BusinessRuleException("Η ζώνη " + e.getKey().getLabel() + " έχει " + free
                        + " ελεύθερες θέσεις, χρειάζονται " + e.getValue());
            }
        }
    }
}
