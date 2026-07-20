package com.shopsphere.dao;

import com.shopsphere.model.Product;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public interface ProductDAO {
    Product create(Product product) throws SQLException;
    Product findById(Long id) throws SQLException;
    boolean update(Product product) throws SQLException;
    List<Product> findAll() throws SQLException;
    List<Product> findAllActive() throws SQLException;
    List<Product> browseProducts(String name, Long categoryId, BigDecimal minPrice, BigDecimal maxPrice, String sortBy, String sortOrder, boolean onlyActive) throws SQLException;
    boolean updateStockAtomic(Long productId, int quantityToDeduct) throws SQLException;
    boolean restoreStock(Long productId, int quantityToRestore) throws SQLException;
    int countTotalActiveProducts() throws SQLException;
    List<Product> findLowStockProducts(int threshold) throws SQLException;
}
