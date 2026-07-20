package com.shopsphere.dao;

import com.shopsphere.model.OrderItem;
import java.sql.SQLException;
import java.util.List;

public interface OrderItemDAO {
    OrderItem create(OrderItem item) throws SQLException;
    List<OrderItem> findByOrderId(Long orderId) throws SQLException;
}
