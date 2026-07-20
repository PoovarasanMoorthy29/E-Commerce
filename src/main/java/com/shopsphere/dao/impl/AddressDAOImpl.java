package com.shopsphere.dao.impl;

import com.shopsphere.config.DbConnectionManager;
import com.shopsphere.dao.AddressDAO;
import com.shopsphere.model.Address;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AddressDAOImpl implements AddressDAO {

    @Override
    public Address create(Address address) throws SQLException {
        String sql = "INSERT INTO addresses (user_id, full_name, phone, address_line, city, state, postal_code, country, is_default, active) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        Connection conn = DbConnectionManager.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, address.getUserId());
            ps.setString(2, address.getFullName());
            ps.setString(3, address.getPhone());
            ps.setString(4, address.getAddressLine());
            ps.setString(5, address.getCity());
            ps.setString(6, address.getState());
            ps.setString(7, address.getPostalCode());
            ps.setString(8, address.getCountry());
            ps.setBoolean(9, address.isDefault());
            ps.setBoolean(10, address.isActive());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    address.setId(rs.getLong(1));
                }
            }
            return address;
        } finally {
            DbConnectionManager.closeConnection(conn);
        }
    }

    @Override
    public Address findById(Long id) throws SQLException {
        String sql = "SELECT * FROM addresses WHERE id = ? AND active = TRUE";
        Connection conn = DbConnectionManager.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToAddress(rs);
                }
            }
        } finally {
            DbConnectionManager.closeConnection(conn);
        }
        return null;
    }

    @Override
    public List<Address> findByUserId(Long userId) throws SQLException {
        String sql = "SELECT * FROM addresses WHERE user_id = ? AND active = TRUE";
        List<Address> list = new ArrayList<>();
        Connection conn = DbConnectionManager.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToAddress(rs));
                }
            }
        } finally {
            DbConnectionManager.closeConnection(conn);
        }
        return list;
    }

    @Override
    public boolean update(Address address) throws SQLException {
        String sql = "UPDATE addresses SET full_name = ?, phone = ?, address_line = ?, city = ?, state = ?, postal_code = ?, country = ?, is_default = ?, active = ? WHERE id = ?";
        Connection conn = DbConnectionManager.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, address.getFullName());
            ps.setString(2, address.getPhone());
            ps.setString(3, address.getAddressLine());
            ps.setString(4, address.getCity());
            ps.setString(5, address.getState());
            ps.setString(6, address.getPostalCode());
            ps.setString(7, address.getCountry());
            ps.setBoolean(8, address.isDefault());
            ps.setBoolean(9, address.isActive());
            ps.setLong(10, address.getId());
            return ps.executeUpdate() > 0;
        } finally {
            DbConnectionManager.closeConnection(conn);
        }
    }

    @Override
    public boolean softDelete(Long id) throws SQLException {
        String sql = "UPDATE addresses SET active = FALSE WHERE id = ?";
        Connection conn = DbConnectionManager.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } finally {
            DbConnectionManager.closeConnection(conn);
        }
    }

    @Override
    public boolean clearDefault(Long userId) throws SQLException {
        String sql = "UPDATE addresses SET is_default = FALSE WHERE user_id = ? AND active = TRUE";
        Connection conn = DbConnectionManager.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            return ps.executeUpdate() > 0;
        } finally {
            DbConnectionManager.closeConnection(conn);
        }
    }

    private Address mapRowToAddress(ResultSet rs) throws SQLException {
        return new Address(
                rs.getLong("id"),
                rs.getLong("user_id"),
                rs.getString("full_name"),
                rs.getString("phone"),
                rs.getString("address_line"),
                rs.getString("city"),
                rs.getString("state"),
                rs.getString("postal_code"),
                rs.getString("country"),
                rs.getBoolean("is_default"),
                rs.getBoolean("active")
        );
    }
}
