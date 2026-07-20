package com.shopsphere.dao;

import com.shopsphere.model.Wishlist;
import java.sql.SQLException;
import java.util.List;

public interface WishlistDAO {
    Wishlist create(Wishlist wishlist) throws SQLException;
    boolean delete(Long userId, Long productId) throws SQLException;
    List<Wishlist> findByUserId(Long userId) throws SQLException;
    boolean exists(Long userId, Long productId) throws SQLException;
}
