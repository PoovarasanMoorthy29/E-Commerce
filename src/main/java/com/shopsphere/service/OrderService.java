package com.shopsphere.service;

import com.shopsphere.enums.OrderStatus;
import com.shopsphere.enums.PaymentMethod;
import com.shopsphere.model.Order;
import com.shopsphere.model.OrderItem;
import java.util.List;

public interface OrderService {
    Order placeOrder(Long userId, Long addressId, PaymentMethod paymentMethod);
    Order getOrderById(Long orderId);
    List<OrderItem> getOrderItems(Long orderId);
    List<Order> getCustomerOrderHistory(Long userId);
    List<Order> getAllOrders();
    boolean cancelOrder(Long userId, Long orderId);
    boolean updateOrderStatus(Long orderId, OrderStatus newStatus);
}
