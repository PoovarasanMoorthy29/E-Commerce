package com.shopsphere.service.impl;

import com.shopsphere.config.DbConnectionManager;
import com.shopsphere.dao.*;
import com.shopsphere.enums.OrderStatus;
import com.shopsphere.enums.PaymentMethod;
import com.shopsphere.enums.PaymentStatus;
import com.shopsphere.exception.*;
import com.shopsphere.model.*;
import com.shopsphere.service.OrderService;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class OrderServiceImpl implements OrderService {

    private final OrderDAO orderDAO;
    private final OrderItemDAO orderItemDAO;
    private final CartDAO cartDAO;
    private final CartItemDAO cartItemDAO;
    private final ProductDAO productDAO;
    private final AddressDAO addressDAO;

    public OrderServiceImpl(OrderDAO orderDAO, OrderItemDAO orderItemDAO, CartDAO cartDAO, CartItemDAO cartItemDAO, ProductDAO productDAO, AddressDAO addressDAO) {
        this.orderDAO = orderDAO;
        this.orderItemDAO = orderItemDAO;
        this.cartDAO = cartDAO;
        this.cartItemDAO = cartItemDAO;
        this.productDAO = productDAO;
        this.addressDAO = addressDAO;
    }

    @Override
    public Order placeOrder(Long userId, Long addressId, PaymentMethod paymentMethod) {
        try {
            // Start transaction
            DbConnectionManager.startTransaction();

            // 1. Fetch Cart
            Cart cart = cartDAO.findByUserId(userId);
            if (cart == null) {
                throw new EmptyCartException("Shopping cart not found.");
            }

            // 2. Fetch Cart Items
            List<CartItem> cartItems = cartItemDAO.findByCartId(cart.getId());
            if (cartItems.isEmpty()) {
                throw new EmptyCartException("Shopping cart is empty. Cannot checkout.");
            }

            // 3. Verify Address
            Address address = addressDAO.findById(addressId);
            if (address == null || !address.getUserId().equals(userId) || !address.isActive()) {
                throw new ShopSphereException("Invalid delivery address selected.");
            }

            // 4. Validate Stock and Calculate Total Amount
            BigDecimal totalAmount = BigDecimal.ZERO;
            for (CartItem item : cartItems) {
                Product product = productDAO.findById(item.getProductId());
                if (product == null || !product.isActive()) {
                    throw new ProductNotFoundException("Product with ID " + item.getProductId() + " not found or is inactive.");
                }
                if (product.getStockQuantity() < item.getQuantity()) {
                    throw new InsufficientStockException("Insufficient stock for product '" + product.getName() + "'. Available: " + product.getStockQuantity());
                }
                BigDecimal subtotal = product.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
                totalAmount = totalAmount.add(subtotal);
            }

            // 5. Setup Order Details
            Order order = new Order();
            order.setUserId(userId);
            order.setAddressId(addressId);
            order.setTotalAmount(totalAmount);
            
            // Set payment and order status
            if (paymentMethod == PaymentMethod.CARD) {
                order.setStatus(OrderStatus.CONFIRMED);
                order.setPaymentStatus(PaymentStatus.PAID); // Simulated success
            } else {
                order.setStatus(OrderStatus.PENDING);
                order.setPaymentStatus(PaymentStatus.PENDING);
            }
            order.setPaymentMethod(paymentMethod);

            // Create Order row
            Order createdOrder = orderDAO.create(order);

            // 6. Create Order Items and Deduct Stock Atomically
            for (CartItem item : cartItems) {
                Product product = productDAO.findById(item.getProductId());
                BigDecimal unitPrice = product.getPrice();
                BigDecimal subtotal = unitPrice.multiply(BigDecimal.valueOf(item.getQuantity()));

                // Create Item Snapshot
                OrderItem orderItem = new OrderItem();
                orderItem.setOrderId(createdOrder.getId());
                orderItem.setProductId(product.getId());
                orderItem.setProductNameSnapshot(product.getName());
                orderItem.setQuantity(item.getQuantity());
                orderItem.setUnitPrice(unitPrice);
                orderItem.setSubtotal(subtotal);
                orderItemDAO.create(orderItem);

                // Deduct stock atomically
                boolean stockUpdated = productDAO.updateStockAtomic(product.getId(), item.getQuantity());
                if (!stockUpdated) {
                    throw new InsufficientStockException("Stock changed concurrently for '" + product.getName() + "'. Checkout rolled back.");
                }
            }

            // 7. Clear Shopping Cart
            cartItemDAO.deleteByCartId(cart.getId());

            // Commit Transaction
            DbConnectionManager.commitTransaction();
            return createdOrder;

        } catch (Exception e) {
            DbConnectionManager.rollbackTransaction();
            if (e instanceof ShopSphereException) {
                throw (ShopSphereException) e;
            }
            throw new ShopSphereException("Checkout failed: " + e.getMessage(), e);
        }
    }

    @Override
    public Order getOrderById(Long orderId) {
        try {
            Order order = orderDAO.findById(orderId);
            if (order == null) {
                throw new OrderNotFoundException("Order with ID " + orderId + " not found.");
            }
            return order;
        } catch (SQLException e) {
            throw new ShopSphereException("Database error retrieving order.", e);
        }
    }

    @Override
    public List<OrderItem> getOrderItems(Long orderId) {
        try {
            return orderItemDAO.findByOrderId(orderId);
        } catch (SQLException e) {
            throw new ShopSphereException("Database error retrieving order items.", e);
        }
    }

    @Override
    public List<Order> getCustomerOrderHistory(Long userId) {
        try {
            return orderDAO.findByUserId(userId);
        } catch (SQLException e) {
            throw new ShopSphereException("Database error retrieving order history.", e);
        }
    }

    @Override
    public List<Order> getAllOrders() {
        try {
            return orderDAO.findAll();
        } catch (SQLException e) {
            throw new ShopSphereException("Database error retrieving all orders.", e);
        }
    }

    @Override
    public boolean cancelOrder(Long userId, Long orderId) {
        try {
            Order order = orderDAO.findById(orderId);
            if (order == null || !order.getUserId().equals(userId)) {
                throw new OrderNotFoundException("Order not found.");
            }

            // Check if status is cancellable
            OrderStatus status = order.getStatus();
            if (status == OrderStatus.SHIPPED || status == OrderStatus.DELIVERED || status == OrderStatus.CANCELLED) {
                throw new InvalidOrderStateException("Order with status '" + status + "' cannot be cancelled.");
            }

            DbConnectionManager.startTransaction();

            // 1. Restore Inventory
            List<OrderItem> items = orderItemDAO.findByOrderId(orderId);
            for (OrderItem item : items) {
                productDAO.restoreStock(item.getProductId(), item.getQuantity());
            }

            // 2. Update Order Status
            order.setStatus(OrderStatus.CANCELLED);
            if (order.getPaymentStatus() == PaymentStatus.PAID) {
                order.setPaymentStatus(PaymentStatus.REFUNDED);
            }
            boolean updated = orderDAO.update(order);

            DbConnectionManager.commitTransaction();
            return updated;

        } catch (Exception e) {
            DbConnectionManager.rollbackTransaction();
            if (e instanceof ShopSphereException) {
                throw (ShopSphereException) e;
            }
            throw new ShopSphereException("Failed to cancel order: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean updateOrderStatus(Long orderId, OrderStatus newStatus) {
        try {
            Order order = orderDAO.findById(orderId);
            if (order == null) {
                throw new OrderNotFoundException("Order not found.");
            }

            DbConnectionManager.startTransaction();

            // If cancelled, we must restore stock (similar to customer cancellation)
            if (newStatus == OrderStatus.CANCELLED && order.getStatus() != OrderStatus.CANCELLED) {
                List<OrderItem> items = orderItemDAO.findByOrderId(orderId);
                for (OrderItem item : items) {
                    productDAO.restoreStock(item.getProductId(), item.getQuantity());
                }
                if (order.getPaymentStatus() == PaymentStatus.PAID) {
                    order.setPaymentStatus(PaymentStatus.REFUNDED);
                }
            }

            // If delivered, payment status for COD becomes PAID
            if (newStatus == OrderStatus.DELIVERED) {
                if (order.getPaymentStatus() == PaymentStatus.PENDING) {
                    order.setPaymentStatus(PaymentStatus.PAID);
                }
            }

            order.setStatus(newStatus);
            boolean updated = orderDAO.update(order);

            DbConnectionManager.commitTransaction();
            return updated;

        } catch (Exception e) {
            DbConnectionManager.rollbackTransaction();
            if (e instanceof ShopSphereException) {
                throw (ShopSphereException) e;
            }
            throw new ShopSphereException("Failed to update order status: " + e.getMessage(), e);
        }
    }
}
