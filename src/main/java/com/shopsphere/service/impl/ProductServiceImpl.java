package com.shopsphere.service.impl;

import com.shopsphere.dao.CategoryDAO;
import com.shopsphere.dao.ProductDAO;
import com.shopsphere.exception.ProductNotFoundException;
import com.shopsphere.exception.ShopSphereException;
import com.shopsphere.model.Category;
import com.shopsphere.model.Product;
import com.shopsphere.service.ProductService;
import com.shopsphere.util.InputValidator;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class ProductServiceImpl implements ProductService {

    private final ProductDAO productDAO;
    private final CategoryDAO categoryDAO;

    public ProductServiceImpl(ProductDAO productDAO, CategoryDAO categoryDAO) {
        this.productDAO = productDAO;
        this.categoryDAO = categoryDAO;
    }

    @Override
    public Product addProduct(Product product) {
        if (product == null) {
            throw new ShopSphereException("Product details cannot be null.");
        }
        if (!InputValidator.isNonEmptyString(product.getName())) {
            throw new ShopSphereException("Product name is required.");
        }
        if (product.getPrice() == null || product.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ShopSphereException("Product price must be greater than zero.");
        }
        if (product.getStockQuantity() < 0) {
            throw new ShopSphereException("Product stock quantity cannot be negative.");
        }
        if (product.getCategoryId() == null) {
            throw new ShopSphereException("Product category ID is required.");
        }

        try {
            Category category = categoryDAO.findById(product.getCategoryId());
            if (category == null) {
                throw new ShopSphereException("Assigned category does not exist.");
            }
            product.setActive(true);
            return productDAO.create(product);
        } catch (SQLException e) {
            throw new ShopSphereException("Database error saving product.", e);
        }
    }

    @Override
    public Product getProductById(Long id) {
        try {
            Product product = productDAO.findById(id);
            if (product == null) {
                throw new ProductNotFoundException("Product with ID " + id + " not found.");
            }
            return product;
        } catch (SQLException e) {
            throw new ShopSphereException("Database error retrieving product.", e);
        }
    }

    @Override
    public boolean updateProduct(Product product) {
        if (product == null || product.getId() == null) {
            throw new ShopSphereException("Product details are invalid.");
        }
        if (!InputValidator.isNonEmptyString(product.getName())) {
            throw new ShopSphereException("Product name is required.");
        }
        if (product.getPrice() == null || product.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ShopSphereException("Product price must be greater than zero.");
        }
        if (product.getStockQuantity() < 0) {
            throw new ShopSphereException("Product stock quantity cannot be negative.");
        }

        try {
            Product existing = productDAO.findById(product.getId());
            if (existing == null) {
                throw new ProductNotFoundException("Product not found.");
            }
            
            if (product.getCategoryId() != null) {
                Category category = categoryDAO.findById(product.getCategoryId());
                if (category == null) {
                    throw new ShopSphereException("Assigned category does not exist.");
                }
            }

            existing.setName(product.getName());
            existing.setDescription(product.getDescription());
            existing.setPrice(product.getPrice());
            existing.setStockQuantity(product.getStockQuantity());
            existing.setCategoryId(product.getCategoryId());
            existing.setActive(product.isActive());

            return productDAO.update(existing);
        } catch (SQLException e) {
            throw new ShopSphereException("Database error updating product.", e);
        }
    }

    @Override
    public boolean deactivateProduct(Long id) {
        try {
            Product product = productDAO.findById(id);
            if (product == null) {
                throw new ProductNotFoundException("Product not found.");
            }
            product.setActive(false);
            return productDAO.update(product);
        } catch (SQLException e) {
            throw new ShopSphereException("Database error deactivating product.", e);
        }
    }

    @Override
    public boolean updateStock(Long productId, int newStock) {
        if (newStock < 0) {
            throw new ShopSphereException("Stock quantity cannot be negative.");
        }
        try {
            Product product = productDAO.findById(productId);
            if (product == null) {
                throw new ProductNotFoundException("Product not found.");
            }
            product.setStockQuantity(newStock);
            return productDAO.update(product);
        } catch (SQLException e) {
            throw new ShopSphereException("Database error updating product stock.", e);
        }
    }

    @Override
    public List<Product> getAllProducts() {
        try {
            return productDAO.findAll();
        } catch (SQLException e) {
            throw new ShopSphereException("Database error retrieving products.", e);
        }
    }

    @Override
    public List<Product> getAllActiveProducts() {
        try {
            return productDAO.findAllActive();
        } catch (SQLException e) {
            throw new ShopSphereException("Database error retrieving active products.", e);
        }
    }

    @Override
    public List<Product> browseAndSearchProducts(String name, Long categoryId, BigDecimal minPrice, BigDecimal maxPrice, String sortBy, String sortOrder, boolean onlyActive) {
        try {
            return productDAO.browseProducts(name, categoryId, minPrice, maxPrice, sortBy, sortOrder, onlyActive);
        } catch (SQLException e) {
            throw new ShopSphereException("Database error searching/browsing products.", e);
        }
    }

    @Override
    public List<Product> getLowStockProducts(int threshold) {
        try {
            return productDAO.findLowStockProducts(threshold);
        } catch (SQLException e) {
            throw new ShopSphereException("Database error retrieving low stock products.", e);
        }
    }
}
