package com.shopsphere.service.impl;

import com.shopsphere.dao.OrderDAO;
import com.shopsphere.dao.ProductDAO;
import com.shopsphere.dao.UserDAO;
import com.shopsphere.exception.ShopSphereException;
import com.shopsphere.model.DashboardStats;
import com.shopsphere.service.DashboardService;

import java.sql.SQLException;

public class DashboardServiceImpl implements DashboardService {

    private final UserDAO userDAO;
    private final ProductDAO productDAO;
    private final OrderDAO orderDAO;

    public DashboardServiceImpl(UserDAO userDAO, ProductDAO productDAO, OrderDAO orderDAO) {
        this.userDAO = userDAO;
        this.productDAO = productDAO;
        this.orderDAO = orderDAO;
    }

    @Override
    public DashboardStats getDashboardStats(int lowStockThreshold) {
        try {
            return new DashboardStats(
                    userDAO.countTotalCustomers(),
                    productDAO.countTotalActiveProducts(),
                    orderDAO.countTotalOrders(),
                    orderDAO.countOrdersByStatus("PENDING"),
                    orderDAO.countOrdersByStatus("DELIVERED"),
                    orderDAO.calculateTotalCompletedRevenue(),
                    productDAO.findLowStockProducts(lowStockThreshold)
            );
        } catch (SQLException e) {
            throw new ShopSphereException("Database error loading dashboard stats: " + e.getMessage(), e);
        }
    }
}
