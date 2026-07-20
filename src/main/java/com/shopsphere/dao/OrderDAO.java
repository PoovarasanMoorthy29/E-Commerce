package com.shopsphere.dao;

import com.shopsphere.model.Order;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public interface OrderDAO {
    Order create(Order order) throws SQLException;
    Order findById(Long id) throws SQLException;
    List<Order> findByUserId(Long userId) throws SQLException;
    List<Order> findAll() throws SQLException;
    boolean update(Order order) throws SQLException;
    int countTotalOrders() throws SQLException;
    int countOrdersByStatus(String status) throws SQLException;
    BigDecimal calculateTotalCompletedRevenue() throws SQLException;
}
