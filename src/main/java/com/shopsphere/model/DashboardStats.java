package com.shopsphere.model;

import java.math.BigDecimal;
import java.util.List;

public class DashboardStats {
    private int totalCustomers;
    private int totalActiveProducts;
    private int totalOrders;
    private int pendingOrders;
    private int deliveredOrders;
    private BigDecimal totalRevenue;
    private List<Product> lowStockProducts;

    public DashboardStats() {}

    public DashboardStats(int totalCustomers, int totalActiveProducts, int totalOrders, int pendingOrders, int deliveredOrders, BigDecimal totalRevenue, List<Product> lowStockProducts) {
        this.totalCustomers = totalCustomers;
        this.totalActiveProducts = totalActiveProducts;
        this.totalOrders = totalOrders;
        this.pendingOrders = pendingOrders;
        this.deliveredOrders = deliveredOrders;
        this.totalRevenue = totalRevenue;
        this.lowStockProducts = lowStockProducts;
    }

    public int getTotalCustomers() {
        return totalCustomers;
    }

    public void setTotalCustomers(int totalCustomers) {
        this.totalCustomers = totalCustomers;
    }

    public int getTotalActiveProducts() {
        return totalActiveProducts;
    }

    public void setTotalActiveProducts(int totalActiveProducts) {
        this.totalActiveProducts = totalActiveProducts;
    }

    public int getTotalOrders() {
        return totalOrders;
    }

    public void setTotalOrders(int totalOrders) {
        this.totalOrders = totalOrders;
    }

    public int getPendingOrders() {
        return pendingOrders;
    }

    public void setPendingOrders(int pendingOrders) {
        this.pendingOrders = pendingOrders;
    }

    public int getDeliveredOrders() {
        return deliveredOrders;
    }

    public void setDeliveredOrders(int deliveredOrders) {
        this.deliveredOrders = deliveredOrders;
    }

    public BigDecimal getTotalRevenue() {
        return totalRevenue;
    }

    public void setTotalRevenue(BigDecimal totalRevenue) {
        this.totalRevenue = totalRevenue;
    }

    public List<Product> getLowStockProducts() {
        return lowStockProducts;
    }

    public void setLowStockProducts(List<Product> lowStockProducts) {
        this.lowStockProducts = lowStockProducts;
    }
}
