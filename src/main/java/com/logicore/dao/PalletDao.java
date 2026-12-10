package com.logicore.dao;

import com.logicore.model.Pallet;
import com.logicore.model.PalletType;
import com.logicore.model.Receipt;
import com.logicore.model.StoragePosition;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Πίνακας pallet ↔ class Pallet. Κλειδί: πελάτης + κωδικός παλέτας (Τ7).
 * Η στήλη position_id είναι η τρέχουσα θέση (NULL όταν η παλέτα δεν είναι στην αποθήκη).
 */
class PalletDao {

    private final Connection con;

    PalletDao(Connection con) {
        this.con = con;
    }

    void insert(Pallet p) throws SQLException {
        String sql = "INSERT INTO pallet (customer_id, pallet_code, pallet_type, is_adr, is_fragile, receipt_id, position_id)"
                + " VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, p.getCustomer().getCustomerId());
            ps.setString(2, p.getPalletCode());
            ps.setString(3, p.getPalletType().name());
            ps.setBoolean(4, p.isAdr());
            ps.setBoolean(5, p.isFragile());
            ps.setInt(6, p.getReceipt().getReceiptId());
            Jdbc.setNullableInt(ps, 7, positionId(p));
            ps.executeUpdate();
        }
    }

    void updatePosition(Pallet p) throws SQLException {
        String sql = "UPDATE pallet SET position_id = ? WHERE customer_id = ? AND pallet_code = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            Jdbc.setNullableInt(ps, 1, positionId(p));
            ps.setInt(2, p.getCustomer().getCustomerId());
            ps.setString(3, p.getPalletCode());
            ps.executeUpdate();
        }
    }

    /** Φορτώνει τις παλέτες, τις βάζει στη θέση τους και στην παραλαβή τους. */
    List<Pallet> findAll(Lookup lookup) throws SQLException {
        List<Pallet> list = new ArrayList<>();
        String sql = "SELECT customer_id, pallet_code, pallet_type, is_adr, is_fragile, receipt_id, position_id"
                + " FROM pallet ORDER BY customer_id, pallet_code";
        try (PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int customerId = rs.getInt("customer_id");
                Pallet p = new Pallet(Lookup.get(lookup.customers, customerId, "πελάτης"), rs.getString("pallet_code"),
                        PalletType.valueOf(rs.getString("pallet_type")), rs.getBoolean("is_adr"),
                        rs.getBoolean("is_fragile"));
                Receipt r = Lookup.get(lookup.receipts, rs.getInt("receipt_id"), "παραλαβή");
                r.addPallet(p);
                StoragePosition pos = Lookup.get(lookup.positions, Jdbc.nullableInt(rs, "position_id"), "θέση");
                if (pos != null) {
                    boolean inactive = !pos.isActive();
                    pos.activate();             // η assignPallet δέχεται μόνο ενεργή θέση
                    pos.assignPallet(p);
                    if (inactive) {
                        pos.deactivate();
                    }
                }
                lookup.pallets.put(Lookup.palletKey(customerId, p.getPalletCode()), p);
                list.add(p);
            }
        }
        return list;
    }

    private static Integer positionId(Pallet p) {
        return p.getPosition() == null ? null : p.getPosition().getPositionId();
    }
}
