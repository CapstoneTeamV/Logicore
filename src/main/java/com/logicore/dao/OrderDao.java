package com.logicore.dao;

import com.logicore.model.CustomerOrder;
import com.logicore.model.OrderStatus;
import com.logicore.model.OrderStatusHistory;
import com.logicore.model.Pallet;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Πίνακες customer_order, order_pallet και order_status_history ↔ class CustomerOrder
 * με τις λίστες pallets και history.
 */
class OrderDao {

    private final Connection con;

    OrderDao(Connection con) {
        this.con = con;
    }

    /** Η παραγγελία, οι παλέτες της και το ιστορικό της. */
    void insert(CustomerOrder o) throws SQLException {
        String sql = "INSERT INTO customer_order (order_code, customer_id, postal_code, address_text, on_demand_date,"
                + " status, truck_id, created_by, created_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, o.getOrderCode());
            ps.setInt(2, o.getCustomer().getCustomerId());
            ps.setString(3, o.getPostalCode());
            ps.setString(4, o.getAddressText());
            ps.setDate(5, Date.valueOf(o.getOnDemandDate()));
            ps.setString(6, o.getStatus().name());
            Jdbc.setNullableInt(ps, 7, o.getTruck() == null ? null : o.getTruck().getTruckId());
            ps.setInt(8, o.getCreatedBy().getUserId());
            ps.setTimestamp(9, Jdbc.timestamp(o.getCreatedAt()));
            ps.executeUpdate();
            o.setOrderId(Jdbc.generatedId(ps));
        }
        String palletSql = "INSERT INTO order_pallet (order_id, customer_id, pallet_code) VALUES (?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(palletSql)) {
            for (Pallet p : o.getPallets()) {
                ps.setInt(1, o.getOrderId());
                ps.setInt(2, p.getCustomer().getCustomerId());
                ps.setString(3, p.getPalletCode());
                ps.addBatch();
            }
            ps.executeBatch();
        }
        insertNewHistory(o);
    }

    /** Κατάσταση και φορτηγό, και όσες εγγραφές ιστορικού δεν έχουν γραφτεί ακόμη. */
    void update(CustomerOrder o) throws SQLException {
        String sql = "UPDATE customer_order SET status = ?, truck_id = ? WHERE order_id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, o.getStatus().name());
            Jdbc.setNullableInt(ps, 2, o.getTruck() == null ? null : o.getTruck().getTruckId());
            ps.setInt(3, o.getOrderId());
            ps.executeUpdate();
        }
        insertNewHistory(o);
    }

    /** Το ιστορικό μόνο προστίθεται: γράφονται οι εγγραφές μετά από όσες έχει ήδη η βάση. */
    private void insertNewHistory(CustomerOrder o) throws SQLException {
        int saved;
        try (PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM order_status_history WHERE order_id = ?")) {
            ps.setInt(1, o.getOrderId());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                saved = rs.getInt(1);
            }
        }
        List<OrderStatusHistory> history = o.getHistory();
        String sql = "INSERT INTO order_status_history (order_id, from_status, to_status, changed_by, changed_at)"
                + " VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            for (OrderStatusHistory h : history.subList(Math.min(saved, history.size()), history.size())) {
                ps.setInt(1, o.getOrderId());
                ps.setString(2, h.getFromStatus() == null ? null : h.getFromStatus().name());
                ps.setString(3, h.getToStatus().name());
                ps.setInt(4, h.getChangedBy().getUserId());
                ps.setTimestamp(5, Jdbc.timestamp(h.getChangedAt()));
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    /** Φορτώνει τις παραγγελίες με τις παλέτες και το ιστορικό τους (οι παλέτες πρέπει να έχουν φορτωθεί). */
    List<CustomerOrder> findAll(Lookup lookup) throws SQLException {
        List<CustomerOrder> list = new ArrayList<>();
        String sql = "SELECT order_id, order_code, customer_id, postal_code, address_text, on_demand_date, status,"
                + " truck_id, created_by, created_at FROM customer_order ORDER BY order_id";
        try (PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                CustomerOrder o = CustomerOrder.restore(rs.getInt("order_id"), rs.getString("order_code"),
                        Lookup.get(lookup.customers, rs.getInt("customer_id"), "πελάτης"),
                        rs.getString("postal_code"), rs.getString("address_text"),
                        rs.getDate("on_demand_date").toLocalDate(),
                        Lookup.get(lookup.users, rs.getInt("created_by"), "χρήστης"),
                        Jdbc.dateTime(rs, "created_at"));
                o.restoreState(OrderStatus.valueOf(rs.getString("status")),
                        Lookup.get(lookup.trucks, Jdbc.nullableInt(rs, "truck_id"), "φορτηγό"));
                lookup.orders.put(o.getOrderId(), o);
                list.add(o);
            }
        }
        loadPallets(lookup);
        loadHistory(lookup);
        return list;
    }

    private void loadPallets(Lookup lookup) throws SQLException {
        String sql = "SELECT order_id, customer_id, pallet_code FROM order_pallet ORDER BY order_id, pallet_code";
        try (PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                CustomerOrder o = Lookup.get(lookup.orders, rs.getInt("order_id"), "παραγγελία");
                o.addPallet(lookup.pallet(rs.getInt("customer_id"), rs.getString("pallet_code")));
            }
        }
    }

    private void loadHistory(Lookup lookup) throws SQLException {
        String sql = "SELECT order_id, from_status, to_status, changed_by, changed_at FROM order_status_history"
                + " ORDER BY order_id, history_id";
        try (PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                CustomerOrder o = Lookup.get(lookup.orders, rs.getInt("order_id"), "παραγγελία");
                String from = rs.getString("from_status");
                o.restoreHistory(new OrderStatusHistory(o, from == null ? null : OrderStatus.valueOf(from),
                        OrderStatus.valueOf(rs.getString("to_status")),
                        Lookup.get(lookup.users, rs.getInt("changed_by"), "χρήστης"),
                        Jdbc.dateTime(rs, "changed_at")));
            }
        }
    }
}
