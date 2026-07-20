package com.shopsphere.dao.impl;

import com.shopsphere.config.DbConnectionManager;
import com.shopsphere.dao.ProductDAO;
import com.shopsphere.model.Product;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductDAOImpl implements ProductDAO {

    @Override
    public Product create(Product product) throws SQLException {
        String sql = "INSERT INTO products (name, description, price, stock_quantity, category_id, active) VALUES (?, ?, ?, ?, ?, ?)";
        Connection conn = DbConnectionManager.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, product.getName());
            ps.setString(2, product.getDescription());
            ps.setBigDecimal(3, product.getPrice());
            ps.setInt(4, product.getStockQuantity());
            if (product.getCategoryId() != null) {
                ps.setLong(5, product.getCategoryId());
            } else {
                ps.setNull(5, Types.BIGINT);
            }
            ps.setBoolean(6, product.isActive());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    product.setId(rs.getLong(1));
                }
            }
            return product;
        } finally {
            DbConnectionManager.closeConnection(conn);
        }
    }

    @Override
    public Product findById(Long id) throws SQLException {
        String sql = "SELECT * FROM products WHERE id = ?";
        Connection conn = DbConnectionManager.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToProduct(rs);
                }
            }
        } finally {
            DbConnectionManager.closeConnection(conn);
        }
        return null;
    }

    @Override
    public boolean update(Product product) throws SQLException {
        String sql = "UPDATE products SET name = ?, description = ?, price = ?, stock_quantity = ?, category_id = ?, active = ? WHERE id = ?";
        Connection conn = DbConnectionManager.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, product.getName());
            ps.setString(2, product.getDescription());
            ps.setBigDecimal(3, product.getPrice());
            ps.setInt(4, product.getStockQuantity());
            if (product.getCategoryId() != null) {
                ps.setLong(5, product.getCategoryId());
            } else {
                ps.setNull(5, Types.BIGINT);
            }
            ps.setBoolean(6, product.isActive());
            ps.setLong(7, product.getId());
            return ps.executeUpdate() > 0;
        } finally {
            DbConnectionManager.closeConnection(conn);
        }
    }

    @Override
    public List<Product> findAll() throws SQLException {
        String sql = "SELECT * FROM products";
        List<Product> list = new ArrayList<>();
        Connection conn = DbConnectionManager.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRowToProduct(rs));
            }
        } finally {
            DbConnectionManager.closeConnection(conn);
        }
        return list;
    }

    @Override
    public List<Product> findAllActive() throws SQLException {
        // Must join categories and check that both product and category are active
        String sql = "SELECT p.* FROM products p JOIN categories c ON p.category_id = c.id WHERE p.active = TRUE AND c.active = TRUE";
        List<Product> list = new ArrayList<>();
        Connection conn = DbConnectionManager.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRowToProduct(rs));
            }
        } finally {
            DbConnectionManager.closeConnection(conn);
        }
        return list;
    }

    @Override
    public List<Product> browseProducts(String name, Long categoryId, BigDecimal minPrice, BigDecimal maxPrice, String sortBy, String sortOrder, boolean onlyActive) throws SQLException {
        StringBuilder sql = new StringBuilder();
        if (onlyActive) {
            sql.append("SELECT p.* FROM products p JOIN categories c ON p.category_id = c.id WHERE p.active = TRUE AND c.active = TRUE");
        } else {
            sql.append("SELECT p.* FROM products p LEFT JOIN categories c ON p.category_id = c.id WHERE 1=1");
        }

        if (name != null && !name.trim().isEmpty()) {
            sql.append(" AND p.name LIKE ?");
        }
        if (categoryId != null) {
            sql.append(" AND p.category_id = ?");
        }
        if (minPrice != null) {
            sql.append(" AND p.price >= ?");
        }
        if (maxPrice != null) {
            sql.append(" AND p.price <= ?");
        }

        // Validate sorting inputs to prevent SQL Injection
        String validSortBy = "price"; // Default sorting field
        if ("name".equalsIgnoreCase(sortBy)) {
            validSortBy = "name";
        } else if ("created_at".equalsIgnoreCase(sortBy)) {
            validSortBy = "created_at";
        }
        
        String validSortOrder = "ASC";
        if ("DESC".equalsIgnoreCase(sortOrder)) {
            validSortOrder = "DESC";
        }

        sql.append(" ORDER BY p.").append(validSortBy).append(" ").append(validSortOrder);

        Connection conn = DbConnectionManager.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int index = 1;
            if (name != null && !name.trim().isEmpty()) {
                ps.setString(index++, "%" + name + "%");
            }
            if (categoryId != null) {
                ps.setLong(index++, categoryId);
            }
            if (minPrice != null) {
                ps.setBigDecimal(index++, minPrice);
            }
            if (maxPrice != null) {
                ps.setBigDecimal(index++, maxPrice);
            }

            try (ResultSet rs = ps.executeQuery()) {
                List<Product> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapRowToProduct(rs));
                }
                return list;
            }
        } finally {
            DbConnectionManager.closeConnection(conn);
        }
    }

    @Override
    public boolean updateStockAtomic(Long productId, int quantityToDeduct) throws SQLException {
        // Atomic deduction
        String sql = "UPDATE products SET stock_quantity = stock_quantity - ? WHERE id = ? AND stock_quantity >= ?";
        Connection conn = DbConnectionManager.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, quantityToDeduct);
            ps.setLong(2, productId);
            ps.setInt(3, quantityToDeduct);
            return ps.executeUpdate() > 0;
        } finally {
            DbConnectionManager.closeConnection(conn);
        }
    }

    @Override
    public boolean restoreStock(Long productId, int quantityToRestore) throws SQLException {
        String sql = "UPDATE products SET stock_quantity = stock_quantity + ? WHERE id = ?";
        Connection conn = DbConnectionManager.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, quantityToRestore);
            ps.setLong(2, productId);
            return ps.executeUpdate() > 0;
        } finally {
            DbConnectionManager.closeConnection(conn);
        }
    }

    @Override
    public int countTotalActiveProducts() throws SQLException {
        String sql = "SELECT COUNT(*) FROM products p JOIN categories c ON p.category_id = c.id WHERE p.active = TRUE AND c.active = TRUE";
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

    @Override
    public List<Product> findLowStockProducts(int threshold) throws SQLException {
        String sql = "SELECT * FROM products WHERE stock_quantity <= ? AND active = TRUE";
        List<Product> list = new ArrayList<>();
        Connection conn = DbConnectionManager.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, threshold);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToProduct(rs));
                }
            }
        } finally {
            DbConnectionManager.closeConnection(conn);
        }
        return list;
    }

    private Product mapRowToProduct(ResultSet rs) throws SQLException {
        return new Product(
                rs.getLong("id"),
                rs.getString("name"),
                rs.getString("description"),
                rs.getBigDecimal("price"),
                rs.getInt("stock_quantity"),
                rs.getObject("category_id") != null ? rs.getLong("category_id") : null,
                rs.getBoolean("active"),
                rs.getTimestamp("created_at"),
                rs.getTimestamp("updated_at")
        );
    }
}
