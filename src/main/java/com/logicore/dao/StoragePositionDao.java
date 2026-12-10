package com.logicore.dao;

import com.logicore.model.StoragePosition;
import com.logicore.model.Zone;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** Πίνακας storage_position ↔ class StoragePosition. Ποια παλέτα έχει η θέση το κρατά ο πίνακας pallet. */
class StoragePositionDao {

    private final Connection con;

    StoragePositionDao(Connection con) {
        this.con = con;
    }

    void insert(StoragePosition p) throws SQLException {
        String sql = "INSERT INTO storage_position (code, zone, is_active) VALUES (?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getCode());
            ps.setString(2, p.getZone().name());
            ps.setBoolean(3, p.isActive());
            ps.executeUpdate();
            p.setPositionId(Jdbc.generatedId(ps));
        }
    }

    List<StoragePosition> findAll() throws SQLException {
        List<StoragePosition> list = new ArrayList<>();
        String sql = "SELECT position_id, code, zone, is_active FROM storage_position ORDER BY position_id";
        try (PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                StoragePosition p = new StoragePosition(rs.getString("code"), Zone.valueOf(rs.getString("zone")));
                p.setPositionId(rs.getInt("position_id"));
                if (!rs.getBoolean("is_active")) {
                    p.deactivate();
                }
                list.add(p);
            }
        }
        return list;
    }
}
