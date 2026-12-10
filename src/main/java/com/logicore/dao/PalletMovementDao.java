package com.logicore.dao;

import com.logicore.model.MovementKind;
import com.logicore.model.PalletMovement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** Πίνακας pallet_movement ↔ class PalletMovement (Τ24). Οι κινήσεις μόνο προστίθενται. */
class PalletMovementDao {

    private final Connection con;

    PalletMovementDao(Connection con) {
        this.con = con;
    }

    void insert(PalletMovement m) throws SQLException {
        String sql = "INSERT INTO pallet_movement (customer_id, pallet_code, kind, moved_at, receipt_id, order_id, user_id)"
                + " VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, m.getPallet().getCustomer().getCustomerId());
            ps.setString(2, m.getPallet().getPalletCode());
            ps.setString(3, m.getKind().name());
            ps.setTimestamp(4, Jdbc.timestamp(m.getMovedAt()));
            Jdbc.setNullableInt(ps, 5, m.getReceipt() == null ? null : m.getReceipt().getReceiptId());
            Jdbc.setNullableInt(ps, 6, m.getOrder() == null ? null : m.getOrder().getOrderId());
            ps.setInt(7, m.getUser().getUserId());
            ps.executeUpdate();
            m.setMovementId(Jdbc.generatedId(ps));
        }
    }

    List<PalletMovement> findAll(Lookup lookup) throws SQLException {
        List<PalletMovement> list = new ArrayList<>();
        String sql = "SELECT movement_id, customer_id, pallet_code, kind, moved_at, receipt_id, order_id, user_id"
                + " FROM pallet_movement ORDER BY moved_at, movement_id";
        try (PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                PalletMovement m = new PalletMovement(lookup.pallet(rs.getInt("customer_id"), rs.getString("pallet_code")),
                        MovementKind.valueOf(rs.getString("kind")), Jdbc.dateTime(rs, "moved_at"),
                        Lookup.get(lookup.users, rs.getInt("user_id"), "χρήστης"));
                m.setMovementId(rs.getInt("movement_id"));
                m.setReceipt(Lookup.get(lookup.receipts, Jdbc.nullableInt(rs, "receipt_id"), "παραλαβή"));
                m.setOrder(Lookup.get(lookup.orders, Jdbc.nullableInt(rs, "order_id"), "παραγγελία"));
                list.add(m);
            }
        }
        return list;
    }
}
