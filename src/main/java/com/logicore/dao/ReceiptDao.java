package com.logicore.dao;

import com.logicore.model.Receipt;
import com.logicore.model.ReceiptStatus;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** Πίνακας receipt ↔ class Receipt. Οι παλέτες της παραλαβής είναι στον πίνακα pallet (receipt_id). */
class ReceiptDao {

    private final Connection con;

    ReceiptDao(Connection con) {
        this.con = con;
    }

    void insert(Receipt r) throws SQLException {
        String sql = "INSERT INTO receipt (receipt_code, customer_id, status, expected_pallets, announced_at, created_by)"
                + " VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, r.getReceiptCode());
            ps.setInt(2, r.getCustomer().getCustomerId());
            ps.setString(3, r.getStatus().name());
            ps.setInt(4, r.getExpectedPallets());
            ps.setTimestamp(5, Jdbc.timestamp(r.getAnnouncedAt()));
            ps.setInt(6, r.getCreatedBy().getUserId());
            ps.executeUpdate();
            r.setReceiptId(Jdbc.generatedId(ps));
        }
    }

    void update(Receipt r) throws SQLException {
        String sql = "UPDATE receipt SET status = ?, received_at = ?, received_by = ? WHERE receipt_id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, r.getStatus().name());
            ps.setTimestamp(2, Jdbc.timestamp(r.getReceivedAt()));
            Jdbc.setNullableInt(ps, 3, r.getReceivedBy() == null ? null : r.getReceivedBy().getUserId());
            ps.setInt(4, r.getReceiptId());
            ps.executeUpdate();
        }
    }

    List<Receipt> findAll(Lookup lookup) throws SQLException {
        List<Receipt> list = new ArrayList<>();
        String sql = "SELECT receipt_id, receipt_code, customer_id, status, expected_pallets, announced_at, created_by,"
                + " received_at, received_by FROM receipt ORDER BY receipt_id";
        try (PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Receipt r = Receipt.restore(rs.getInt("receipt_id"), rs.getString("receipt_code"),
                        Lookup.get(lookup.customers, rs.getInt("customer_id"), "πελάτης"),
                        rs.getInt("expected_pallets"),
                        Lookup.get(lookup.users, rs.getInt("created_by"), "χρήστης"),
                        Jdbc.dateTime(rs, "announced_at"));
                r.restoreState(ReceiptStatus.valueOf(rs.getString("status")), Jdbc.dateTime(rs, "received_at"),
                        Lookup.get(lookup.users, Jdbc.nullableInt(rs, "received_by"), "χρήστης"));
                list.add(r);
            }
        }
        return list;
    }
}
