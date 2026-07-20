package com.shopsphere.dao.impl;

import com.shopsphere.config.DbConnectionManager;
import com.shopsphere.dao.CartDAO;
import com.shopsphere.model.Cart;

import java.sql.*;

public class CartDAOImpl implements CartDAO {

    @Override
    public Cart create(Cart cart) throws SQLException {
        String sql = "INSERT INTO carts (user_id) VALUES (?)";
        Connection conn = DbConnectionManager.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, cart.getUserId());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    cart.setId(rs.getLong(1));
                }
            }
            return cart;
        } finally {
            DbConnectionManager.closeConnection(conn);
        }
    }

    @Override
    public Cart findByUserId(Long userId) throws SQLException {
        String sql = "SELECT * FROM carts WHERE user_id = ?";
        Connection conn = DbConnectionManager.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Cart(rs.getLong("id"), rs.getLong("user_id"));
                }
            }
        } finally {
            DbConnectionManager.closeConnection(conn);
        }
        return null;
    }

    @Override
    public Cart findById(Long id) throws SQLException {
        String sql = "SELECT * FROM carts WHERE id = ?";
        Connection conn = DbConnectionManager.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Cart(rs.getLong("id"), rs.getLong("user_id"));
                }
            }
        } finally {
            DbConnectionManager.closeConnection(conn);
        }
        return null;
    }
}
