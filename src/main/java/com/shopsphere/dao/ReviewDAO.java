package com.shopsphere.dao;

import com.shopsphere.model.Review;
import java.sql.SQLException;
import java.util.List;

public interface ReviewDAO {
    Review create(Review review) throws SQLException;
    Review findById(Long id) throws SQLException;
    Review findByUserAndProduct(Long userId, Long productId) throws SQLException;
    List<Review> findByProductId(Long productId) throws SQLException;
    boolean update(Review review) throws SQLException;
    boolean hasPurchasedProduct(Long userId, Long productId) throws SQLException;
}
