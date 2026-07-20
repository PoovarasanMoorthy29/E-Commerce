package com.shopsphere.dao;

import com.shopsphere.model.Category;
import java.sql.SQLException;
import java.util.List;

public interface CategoryDAO {
    Category create(Category category) throws SQLException;
    Category findById(Long id) throws SQLException;
    Category findByName(String name) throws SQLException;
    boolean update(Category category) throws SQLException;
    List<Category> findAll() throws SQLException;
    List<Category> findAllActive() throws SQLException;
}
