package com.shopsphere.dao;

import com.shopsphere.model.Cart;
import java.sql.SQLException;

public interface CartDAO {
    Cart create(Cart cart) throws SQLException;
    Cart findByUserId(Long userId) throws SQLException;
    Cart findById(Long id) throws SQLException;
}
