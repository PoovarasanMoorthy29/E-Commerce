package com.shopsphere.service;

import com.shopsphere.model.DashboardStats;

public interface DashboardService {
    DashboardStats getDashboardStats(int lowStockThreshold);
}
