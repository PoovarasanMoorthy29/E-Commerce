package com.shopsphere.dao.impl;

import com.shopsphere.config.DbConnectionManager;
import com.shopsphere.dao.UserDAO;
import com.shopsphere.enums.UserRole;
import com.shopsphere.model.User;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDAOImpl implements UserDAO {

    @Override
    public User create(User user) throws SQLException {
        String sql = "INSERT INTO users (full_name, email, password_hash, phone, role) VALUES (?, ?, ?, ?, ?)";
        Connection conn = DbConnectionManager.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, user.getFullName());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPasswordHash());
            ps.setString(4, user.getPhone());
            ps.setString(5, user.getRole().name());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    user.setId(rs.getLong(1));
                }
            }
            return user;
        } finally {
            DbConnectionManager.closeConnection(conn);
        }
    }

    @Override
    public User findById(Long id) throws SQLException {
        String sql = "SELECT * FROM users WHERE id = ?";
        Connection conn = DbConnectionManager.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToUser(rs);
                }
            }
        } finally {
            DbConnectionManager.closeConnection(conn);
        }
        return null;
    }

    @Override
    public User findByEmail(String email) throws SQLException {
        String sql = "SELECT * FROM users WHERE email = ?";
        Connection conn = DbConnectionManager.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToUser(rs);
                }
            }
        } finally {
            DbConnectionManager.closeConnection(conn);
        }
        return null;
    }

    @Override
    public boolean update(User user) throws SQLException {
        String sql = "UPDATE users SET full_name = ?, password_hash = ?, phone = ?, role = ? WHERE id = ?";
        Connection conn = DbConnectionManager.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getFullName());
            ps.setString(2, user.getPasswordHash());
            ps.setString(3, user.getPhone());
            ps.setString(4, user.getRole().name());
            ps.setLong(5, user.getId());
            return ps.executeUpdate() > 0;
        } finally {
            DbConnectionManager.closeConnection(conn);
        }
    }

    @Override
    public List<User> findAllCustomers() throws SQLException {
        String sql = "SELECT * FROM users WHERE role = 'CUSTOMER'";
        List<User> customers = new ArrayList<>();
        Connection conn = DbConnectionManager.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                customers.add(mapRowToUser(rs));
            }
        } finally {
            DbConnectionManager.closeConnection(conn);
        }
        return customers;
    }

    @Override
    public int countTotalCustomers() throws SQLException {
        String sql = "SELECT COUNT(*) FROM users WHERE role = 'CUSTOMER'";
        Connection conn = DbConnectionManager.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } finally {
            DbConnectionManager.closeConnection(conn);
        }
        return 0;
    }

    private User mapRowToUser(ResultSet rs) throws SQLException {
        return new User(
                rs.getLong("id"),
                rs.getString("full_name"),
                rs.getString("email"),
                rs.getString("password_hash"),
                rs.getString("phone"),
                UserRole.valueOf(rs.getString("role")),
                rs.getTimestamp("created_at")
        );
    }
}
