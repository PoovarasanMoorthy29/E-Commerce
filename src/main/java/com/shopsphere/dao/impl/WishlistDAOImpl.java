package com.shopsphere.dao.impl;

import com.shopsphere.config.DbConnectionManager;
import com.shopsphere.dao.WishlistDAO;
import com.shopsphere.model.Wishlist;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class WishlistDAOImpl implements WishlistDAO {

    @Override
    public Wishlist create(Wishlist wishlist) throws SQLException {
        String sql = "INSERT INTO wishlists (user_id, product_id) VALUES (?, ?)";
        Connection conn = DbConnectionManager.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, wishlist.getUserId());
            ps.setLong(2, wishlist.getProductId());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    wishlist.setId(rs.getLong(1));
                }
            }
            return wishlist;
        } finally {
            DbConnectionManager.closeConnection(conn);
        }
    }

    @Override
    public boolean delete(Long userId, Long productId) throws SQLException {
        String sql = "DELETE FROM wishlists WHERE user_id = ? AND product_id = ?";
        Connection conn = DbConnectionManager.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setLong(2, productId);
            return ps.executeUpdate() > 0;
        } finally {
            DbConnectionManager.closeConnection(conn);
        }
    }

    @Override
    public List<Wishlist> findByUserId(Long userId) throws SQLException {
        String sql = "SELECT * FROM wishlists WHERE user_id = ?";
        List<Wishlist> list = new ArrayList<>();
        Connection conn = DbConnectionManager.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Wishlist(
                            rs.getLong("id"),
                            rs.getLong("user_id"),
                            rs.getLong("product_id")
                    ));
                }
            }
        } finally {
            DbConnectionManager.closeConnection(conn);
        }
        return list;
    }

    @Override
    public boolean exists(Long userId, Long productId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM wishlists WHERE user_id = ? AND product_id = ?";
        Connection conn = DbConnectionManager.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setLong(2, productId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } finally {
            DbConnectionManager.closeConnection(conn);
        }
        return false;
    }
}
