package com.app.service;

import com.app.model.Product;
import com.app.model.PurchaseOrder;
import com.app.repository.ProductRepository;
import com.app.repository.PurchaseOrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DashboardService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private PurchaseOrderRepository purchaseOrderRepository;

    @Transactional(readOnly = true)
    public Map<String, Object> getDashboardStats() {

        Map<String, Object> stats = new HashMap<>();

        List<Product> allProducts = productRepository.findAll();
        stats.put("totalProducts", allProducts.size());

        int lowStockCount = 0;
        double totalValue = 0.0;

        Map<String, Integer> categoryCount = new HashMap<>();
        Map<String, Double> categoryValue = new HashMap<>();

        for (Product p : allProducts) {
            int minStock = (p.getMinStock() != null) ? p.getMinStock() : 5;

            if (p.getStock() <= minStock) {
                lowStockCount++;
            }

            double productValue = p.getPrice() * p.getStock();
            totalValue += productValue;

            String category = (p.getCategory() == null || p.getCategory().isEmpty())
                    ? "Uncategorized"
                    : p.getCategory();

            categoryCount.put(category, categoryCount.getOrDefault(category, 0) + 1);
            categoryValue.put(category, categoryValue.getOrDefault(category, 0.0) + productValue);
        }

        stats.put("lowStockItems", lowStockCount);
        stats.put("totalInventoryValue", totalValue);
        stats.put("categoryCount", categoryCount);
        stats.put("categoryValue", categoryValue);

        List<PurchaseOrder> allOrders = purchaseOrderRepository.findAll();

        int activeShipments = 0;
        int delivered = 0;
        int pending = 0;

        List<Map<String, Object>> recentOrders = new ArrayList<>();

        for (PurchaseOrder po : allOrders) {

            String status = (po.getStatus() != null)
                    ? po.getStatus().toUpperCase()
                    : "PENDING";

            switch (status) {
                case "IN_TRANSIT", "ORDERED" -> activeShipments++;
                case "DELIVERED" -> delivered++;
                default -> pending++;
            }

            if (recentOrders.size() < 5) {
                Map<String, Object> order = new HashMap<>();
                order.put("id", po.getId());
                order.put("status", status);
                order.put("supplierName",
                        po.getSupplier() != null ? po.getSupplier().getName() : "Unknown");
                order.put("productName", po.getProductName());
                order.put("expectedDate", po.getExpectedDate());
                order.put("totalAmount", po.getTotalAmount());
                recentOrders.add(order);
            }
        }

        stats.put("activeShipments", activeShipments);
        stats.put("deliveredOrders", delivered);
        stats.put("pendingOrders", pending);
        stats.put("totalOrders", allOrders.size());
        stats.put("recentOrders", recentOrders);

        return stats;
    }
}

