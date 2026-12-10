package com.logicore.dao;

import com.logicore.model.User;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** Πίνακας app_user ↔ class User. */
class UserDao {

    private final Connection con;

    UserDao(Connection con) {
        this.con = con;
    }

    void insert(User u) throws SQLException {
        String sql = "INSERT INTO app_user (username, full_name, password_hash, role, is_active) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, u.getUsername());
            ps.setString(2, u.getFullName());
            ps.setString(3, u.getPasswordHash());
            ps.setString(4, u.getRole().name());
            ps.setBoolean(5, u.isActive());
            ps.executeUpdate();
            u.setUserId(Jdbc.generatedId(ps));
        }
    }

    void update(User u) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("UPDATE app_user SET is_active = ? WHERE user_id = ?")) {
            ps.setBoolean(1, u.isActive());
            ps.setInt(2, u.getUserId());
            ps.executeUpdate();
        }
    }

    List<User> findAll() throws SQLException {
        List<User> list = new ArrayList<>();
        String sql = "SELECT user_id, username, full_name, password_hash, role, is_active FROM app_user ORDER BY user_id";
        try (PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                User u = new User();
                u.setUserId(rs.getInt("user_id"));
                u.setUsername(rs.getString("username"));
                u.setFullName(rs.getString("full_name"));
                u.setPasswordHash(rs.getString("password_hash"));
                u.setRole(User.Role.valueOf(rs.getString("role")));
                if (!rs.getBoolean("is_active")) {
                    u.deactivate();
                }
                list.add(u);
            }
        }
        return list;
    }
}
