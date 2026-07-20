package com.shopsphere.dao.impl;

import com.shopsphere.config.DbConnectionManager;
import com.shopsphere.dao.CategoryDAO;
import com.shopsphere.model.Category;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CategoryDAOImpl implements CategoryDAO {

    @Override
    public Category create(Category category) throws SQLException {
        String sql = "INSERT INTO categories (name, description, active) VALUES (?, ?, ?)";
        Connection conn = DbConnectionManager.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, category.getName());
            ps.setString(2, category.getDescription());
            ps.setBoolean(3, category.isActive());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    category.setId(rs.getLong(1));
                }
            }
            return category;
        } finally {
            DbConnectionManager.closeConnection(conn);
        }
    }

    @Override
    public Category findById(Long id) throws SQLException {
        String sql = "SELECT * FROM categories WHERE id = ?";
        Connection conn = DbConnectionManager.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToCategory(rs);
                }
            }
        } finally {
            DbConnectionManager.closeConnection(conn);
        }
        return null;
    }

    @Override
    public Category findByName(String name) throws SQLException {
        String sql = "SELECT * FROM categories WHERE name = ?";
        Connection conn = DbConnectionManager.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToCategory(rs);
                }
            }
        } finally {
            DbConnectionManager.closeConnection(conn);
        }
        return null;
    }

    @Override
    public boolean update(Category category) throws SQLException {
        String sql = "UPDATE categories SET name = ?, description = ?, active = ? WHERE id = ?";
        Connection conn = DbConnectionManager.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, category.getName());
            ps.setString(2, category.getDescription());
            ps.setBoolean(3, category.isActive());
            ps.setLong(4, category.getId());
            return ps.executeUpdate() > 0;
        } finally {
            DbConnectionManager.closeConnection(conn);
        }
    }

    @Override
    public List<Category> findAll() throws SQLException {
        String sql = "SELECT * FROM categories";
        List<Category> list = new ArrayList<>();
        Connection conn = DbConnectionManager.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRowToCategory(rs));
            }
        } finally {
            DbConnectionManager.closeConnection(conn);
        }
        return list;
    }

    @Override
    public List<Category> findAllActive() throws SQLException {
        String sql = "SELECT * FROM categories WHERE active = TRUE";
        List<Category> list = new ArrayList<>();
        Connection conn = DbConnectionManager.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRowToCategory(rs));
            }
        } finally {
            DbConnectionManager.closeConnection(conn);
        }
        return list;
    }

    private Category mapRowToCategory(ResultSet rs) throws SQLException {
        return new Category(
                rs.getLong("id"),
                rs.getString("name"),
                rs.getString("description"),
                rs.getBoolean("active")
        );
    }
}
