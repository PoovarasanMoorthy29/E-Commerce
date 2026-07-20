package com.shopsphere.dao;

import com.shopsphere.model.CartItem;
import java.sql.SQLException;
import java.util.List;

public interface CartItemDAO {
    CartItem create(CartItem item) throws SQLException;
    CartItem findById(Long id) throws SQLException;
    CartItem findByCartAndProduct(Long cartId, Long productId) throws SQLException;
    List<CartItem> findByCartId(Long cartId) throws SQLException;
    boolean update(CartItem item) throws SQLException;
    boolean delete(Long id) throws SQLException;
    boolean deleteByCartId(Long cartId) throws SQLException;
}
