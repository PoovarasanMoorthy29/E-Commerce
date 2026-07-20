package com.shopsphere.service;

import com.shopsphere.model.Category;
import java.util.List;

public interface CategoryService {
    Category addCategory(Category category);
    Category getCategoryById(Long id);
    Category getCategoryByName(String name);
    boolean updateCategory(Category category);
    List<Category> getAllCategories();
    List<Category> getAllActiveCategories();
    boolean deactivateCategory(Long categoryId);
}
