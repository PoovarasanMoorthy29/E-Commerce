package com.shopsphere.service;

import com.shopsphere.model.Product;
import java.math.BigDecimal;
import java.util.List;

public interface ProductService {
    Product addProduct(Product product);
    Product getProductById(Long id);
    boolean updateProduct(Product product);
    boolean deactivateProduct(Long id);
    boolean updateStock(Long productId, int newStock);
    List<Product> getAllProducts();
    List<Product> getAllActiveProducts();
    List<Product> browseAndSearchProducts(String name, Long categoryId, BigDecimal minPrice, BigDecimal maxPrice, String sortBy, String sortOrder, boolean onlyActive);
    List<Product> getLowStockProducts(int threshold);
}
