package com.logicore.dao;

import com.logicore.model.Truck;
import com.logicore.model.TruckType;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** Πίνακας truck ↔ class Truck. */
class TruckDao {

    private final Connection con;

    TruckDao(Connection con) {
        this.con = con;
    }

    void insert(Truck t) throws SQLException {
        String sql = "INSERT INTO truck (plate, truck_type, capacity, is_active) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, t.getPlate());
            ps.setString(2, t.getTruckType().name());
            ps.setDouble(3, t.getCapacity());
            ps.setBoolean(4, t.isActive());
            ps.executeUpdate();
            t.setTruckId(Jdbc.generatedId(ps));
        }
    }

    List<Truck> findAll() throws SQLException {
        List<Truck> list = new ArrayList<>();
        String sql = "SELECT truck_id, plate, truck_type, capacity, is_active FROM truck ORDER BY truck_id";
        try (PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Truck t = new Truck(rs.getString("plate"), TruckType.valueOf(rs.getString("truck_type")),
                        rs.getDouble("capacity"));
                t.setTruckId(rs.getInt("truck_id"));
                if (!rs.getBoolean("is_active")) {
                    t.deactivate();
                }
                list.add(t);
            }
        }
        return list;
    }
}
