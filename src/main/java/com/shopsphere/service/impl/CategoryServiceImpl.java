package com.shopsphere.service.impl;

import com.shopsphere.dao.CategoryDAO;
import com.shopsphere.exception.ShopSphereException;
import com.shopsphere.model.Category;
import com.shopsphere.service.CategoryService;
import com.shopsphere.util.InputValidator;

import java.sql.SQLException;
import java.util.List;

public class CategoryServiceImpl implements CategoryService {

    private final CategoryDAO categoryDAO;

    public CategoryServiceImpl(CategoryDAO categoryDAO) {
        this.categoryDAO = categoryDAO;
    }

    @Override
    public Category addCategory(Category category) {
        if (category == null) {
            throw new ShopSphereException("Category details cannot be null.");
        }
        if (!InputValidator.isNonEmptyString(category.getName())) {
            throw new ShopSphereException("Category name is required.");
        }

        try {
            if (categoryDAO.findByName(category.getName()) != null) {
                throw new ShopSphereException("Category '" + category.getName() + "' already exists.");
            }
            category.setActive(true);
            return categoryDAO.create(category);
        } catch (SQLException e) {
            throw new ShopSphereException("Database error saving category.", e);
        }
    }

    @Override
    public Category getCategoryById(Long id) {
        try {
            Category category = categoryDAO.findById(id);
            if (category == null) {
                throw new ShopSphereException("Category not found.");
            }
            return category;
        } catch (SQLException e) {
            throw new ShopSphereException("Database error fetching category.", e);
        }
    }

    @Override
    public Category getCategoryByName(String name) {
        try {
            return categoryDAO.findByName(name);
        } catch (SQLException e) {
            throw new ShopSphereException("Database error searching category.", e);
        }
    }

    @Override
    public boolean updateCategory(Category category) {
        if (category == null || category.getId() == null) {
            throw new ShopSphereException("Category details are invalid.");
        }
        if (!InputValidator.isNonEmptyString(category.getName())) {
            throw new ShopSphereException("Category name is required.");
        }

        try {
            Category existing = categoryDAO.findById(category.getId());
            if (existing == null) {
                throw new ShopSphereException("Category not found.");
            }
            // Check name uniqueness if changed
            if (!existing.getName().equalsIgnoreCase(category.getName())) {
                if (categoryDAO.findByName(category.getName()) != null) {
                    throw new ShopSphereException("Category name '" + category.getName() + "' is already in use.");
                }
            }
            existing.setName(category.getName());
            existing.setDescription(category.getDescription());
            existing.setActive(category.isActive());
            return categoryDAO.update(existing);
        } catch (SQLException e) {
            throw new ShopSphereException("Database error updating category.", e);
        }
    }

    @Override
    public List<Category> getAllCategories() {
        try {
            return categoryDAO.findAll();
        } catch (SQLException e) {
            throw new ShopSphereException("Database error retrieving categories.", e);
        }
    }

    @Override
    public List<Category> getAllActiveCategories() {
        try {
            return categoryDAO.findAllActive();
        } catch (SQLException e) {
            throw new ShopSphereException("Database error retrieving active categories.", e);
        }
    }

    @Override
    public boolean deactivateCategory(Long categoryId) {
        try {
            Category category = categoryDAO.findById(categoryId);
            if (category == null) {
                throw new ShopSphereException("Category not found.");
            }
            category.setActive(false);
            return categoryDAO.update(category);
        } catch (SQLException e) {
            throw new ShopSphereException("Database error deactivating category.", e);
        }
    }
}
