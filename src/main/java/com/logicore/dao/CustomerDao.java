package com.logicore.dao;

import com.logicore.model.Customer;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** Πίνακας customer ↔ class Customer. */
class CustomerDao {

    private final Connection con;

    CustomerDao(Connection con) {
        this.con = con;
    }

    void insert(Customer c) throws SQLException {
        String sql = "INSERT INTO customer (customer_code, name, vat_number, contact_phone, contact_email, is_active)"
                + " VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, c.getCustomerCode());
            ps.setString(2, c.getName());
            ps.setString(3, c.getVatNumber());
            ps.setString(4, c.getContactPhone());
            ps.setString(5, c.getContactEmail());
            ps.setBoolean(6, c.isActive());
            ps.executeUpdate();
            c.setCustomerId(Jdbc.generatedId(ps));
        }
    }

    List<Customer> findAll() throws SQLException {
        List<Customer> list = new ArrayList<>();
        String sql = "SELECT customer_id, customer_code, name, vat_number, contact_phone, contact_email, is_active"
                + " FROM customer ORDER BY customer_id";
        try (PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Customer c = new Customer(rs.getString("name"), rs.getString("vat_number"));
                c.setCustomerId(rs.getInt("customer_id"));
                c.setCustomerCode(rs.getInt("customer_code"));
                c.setContactPhone(rs.getString("contact_phone"));
                c.setContactEmail(rs.getString("contact_email"));
                if (!rs.getBoolean("is_active")) {
                    c.deactivate();
                }
                list.add(c);
            }
        }
        return list;
    }
}
