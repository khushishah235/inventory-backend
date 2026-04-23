package com.app.controller;

import com.app.model.Product;
import com.app.model.PurchaseOrder;
import com.app.repository.ProductRepository;
import com.app.repository.PurchaseOrderRepository;
import com.app.service.DashboardService;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * Dashboard Controller - Provides real statistics from the database
 */
@RestController
@RequestMapping("/api/dashboard")
@CrossOrigin(origins = "*")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/stats")
    public Map<String, Object> getDashboardStats() {
        return dashboardService.getDashboardStats();
    }
}

