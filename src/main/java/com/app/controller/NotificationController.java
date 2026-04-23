package com.app.controller;

import com.app.model.Product;
import com.app.model.PurchaseOrder;
import com.app.repository.ProductRepository;
import com.app.repository.PurchaseOrderRepository;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;

@RestController
@RequestMapping("/api/notifications")
@CrossOrigin(origins = "*")
public class NotificationController {

    private final ProductRepository productRepository;
    private final PurchaseOrderRepository purchaseOrderRepository;

    public NotificationController(ProductRepository productRepository,
                                   PurchaseOrderRepository purchaseOrderRepository) {
        this.productRepository = productRepository;
        this.purchaseOrderRepository = purchaseOrderRepository;
    }

    @GetMapping
    public List<Map<String, Object>> getNotifications() {
        List<Map<String, Object>> notifications = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();
        int notificationId = 1;

        // Get all products
        List<Product> allProducts = productRepository.findAll();
        
        // Get all purchase orders
        List<PurchaseOrder> allOrders = purchaseOrderRepository.findAll();

        // 1. Low Stock Alerts
        // Note: Since we don't track when products were last updated, we'll use current time
        // In a real system, you'd track product update timestamps
        for (Product product : allProducts) {
            int stock = product.getStock();
            int minStock = (product.getMinStock() != null) ? product.getMinStock() : 5;
            
            if (stock > 0 && stock <= minStock) {
                Map<String, Object> notification = new HashMap<>();
                notification.put("id", notificationId++);
                notification.put("title", String.format("Low stock alert: %s (%d remaining, min: %d)", 
                    product.getName(), stock, minStock));
                // Use current time for low stock alerts (they're current state)
                notification.put("time", getRelativeTime(now));
                notification.put("timestamp", now.atOffset(ZoneOffset.UTC).format(DateTimeFormatter.ISO_INSTANT));
                notification.put("type", "Warnings");
                notification.put("read", false);
                notification.put("iconType", "alertCircle");
                notification.put("iconColor", "yellow");
                notifications.add(notification);
            } else if (stock == 0) {
                Map<String, Object> notification = new HashMap<>();
                notification.put("id", notificationId++);
                notification.put("title", String.format("Out of stock: %s (SKU: %s) - 0 units remaining", 
                    product.getName(), product.getSku()));
                // Use current time for out of stock alerts (they're current state)
                notification.put("time", getRelativeTime(now));
                notification.put("timestamp", now.atOffset(ZoneOffset.UTC).format(DateTimeFormatter.ISO_INSTANT));
                notification.put("type", "Errors");
                notification.put("read", false);
                notification.put("iconType", "alertCircle");
                notification.put("iconColor", "red");
                notifications.add(notification);
            }
        }

        // 2. Purchase Order Notifications
        for (PurchaseOrder po : allOrders) {
            String status = (po.getStatus() != null) ? po.getStatus().toUpperCase() : "PENDING";
            String supplierName = (po.getSupplier() != null) ? po.getSupplier().getName() : "Unknown Supplier";
            String poNumber = String.format("PO-%04d", po.getId());
            
            LocalDateTime createdAt = po.getCreatedAt();
            if (createdAt == null && po.getOrderDate() != null) {
                createdAt = po.getOrderDate().atStartOfDay();
            }
            if (createdAt == null) {
                createdAt = now;
            }
            
            long hoursAgo = ChronoUnit.HOURS.between(createdAt, now);

            // Recent deliveries (within last 24 hours)
            if (status.equals("DELIVERED") && hoursAgo < 24) {
                Map<String, Object> notification = new HashMap<>();
                notification.put("id", notificationId++);
                notification.put("title", String.format("Purchase Order %s from %s has been delivered", 
                    poNumber, supplierName));
                notification.put("time", getRelativeTime(createdAt));
                notification.put("timestamp", createdAt.atOffset(ZoneOffset.UTC).format(DateTimeFormatter.ISO_INSTANT));
                notification.put("type", "Success");
                notification.put("read", hoursAgo > 2);
                notification.put("iconType", "truck");
                notification.put("iconColor", "green");
                notifications.add(notification);
            }
            
            // Status changes to IN_TRANSIT
            if (status.equals("IN_TRANSIT") && hoursAgo < 48) {
                LocalDateTime transitTime = createdAt.plusHours(8);
                Map<String, Object> notification = new HashMap<>();
                notification.put("id", notificationId++);
                notification.put("title", String.format("Purchase Order %s status changed to IN_TRANSIT", poNumber));
                notification.put("time", getRelativeTime(transitTime));
                notification.put("timestamp", transitTime.atOffset(ZoneOffset.UTC).format(DateTimeFormatter.ISO_INSTANT));
                notification.put("type", "Information");
                notification.put("read", hoursAgo > 4);
                notification.put("iconType", "truck");
                notification.put("iconColor", "blue");
                notifications.add(notification);
            }
            
            // Status changes to OUT_FOR_DELIVERY
            if (status.equals("OUT_FOR_DELIVERY") && hoursAgo < 48) {
                LocalDateTime deliveryTime = createdAt.plusHours(10);
                Map<String, Object> notification = new HashMap<>();
                notification.put("id", notificationId++);
                notification.put("title", String.format("Purchase Order %s status changed to OUT_FOR_DELIVERY", poNumber));
                notification.put("time", getRelativeTime(deliveryTime));
                notification.put("timestamp", deliveryTime.atOffset(ZoneOffset.UTC).format(DateTimeFormatter.ISO_INSTANT));
                notification.put("type", "Information");
                notification.put("read", hoursAgo > 4);
                notification.put("iconType", "truck");
                notification.put("iconColor", "blue");
                notifications.add(notification);
            }
            
            // Approved purchase orders
            if ("APPROVED".equals(po.getApprovalStatus()) && hoursAgo < 48) {
                Map<String, Object> notification = new HashMap<>();
                notification.put("id", notificationId++);
                String amount = po.getTotalAmount() != null ? 
                    String.format("$%.2f", po.getTotalAmount()) : "$0.00";
                notification.put("title", String.format("Purchase Order %s approved for %s", poNumber, amount));
                notification.put("time", getRelativeTime(createdAt));
                notification.put("timestamp", createdAt.atOffset(ZoneOffset.UTC).format(DateTimeFormatter.ISO_INSTANT));
                notification.put("type", "Success");
                notification.put("read", hoursAgo > 6);
                notification.put("iconType", "check");
                notification.put("iconColor", "green");
                notifications.add(notification);
            }
            
            // Rejected purchase orders
            if ("REJECTED".equals(po.getApprovalStatus()) && hoursAgo < 72) {
                Map<String, Object> notification = new HashMap<>();
                notification.put("id", notificationId++);
                notification.put("title", String.format("Purchase Order %s rejected - %s", poNumber, 
                    po.getProductName() != null ? "Invalid information" : "Budget exceeded"));
                notification.put("time", getRelativeTime(createdAt));
                notification.put("timestamp", createdAt.atOffset(ZoneOffset.UTC).format(DateTimeFormatter.ISO_INSTANT));
                notification.put("type", "Errors");
                notification.put("read", hoursAgo > 12);
                notification.put("iconType", "alertCircle");
                notification.put("iconColor", "red");
                notifications.add(notification);
            }
            
            // Delayed shipments (expected date passed but not delivered)
            if (po.getExpectedDate() != null && 
                po.getExpectedDate().isBefore(java.time.LocalDate.now()) && 
                !status.equals("DELIVERED") && 
                hoursAgo < 168) { // within last week
                LocalDateTime delayTime = po.getExpectedDate().atStartOfDay();
                Map<String, Object> notification = new HashMap<>();
                notification.put("id", notificationId++);
                long daysDelayed = ChronoUnit.DAYS.between(po.getExpectedDate(), java.time.LocalDate.now());
                notification.put("title", String.format("Shipment delay: %s from %s delayed by %d day(s)", 
                    poNumber, supplierName, daysDelayed));
                notification.put("time", getRelativeTime(delayTime));
                notification.put("timestamp", delayTime.atOffset(ZoneOffset.UTC).format(DateTimeFormatter.ISO_INSTANT));
                notification.put("type", "Errors");
                notification.put("read", daysDelayed > 1);
                notification.put("iconType", "truck");
                notification.put("iconColor", "red");
                notifications.add(notification);
            }
        }

        // 3. Stock replenishment notifications (products that were low but are now restocked)
        // This would require tracking previous stock levels, so we'll skip for now
        
        // 4. Inventory value milestone (if total value is significant)
        // Only show if value is above threshold and we have products
        if (allProducts.size() > 0) {
            double totalValue = 0.0;
            for (Product p : allProducts) {
                totalValue += p.getPrice() * p.getStock();
            }
            if (totalValue > 100000) {
                Map<String, Object> notification = new HashMap<>();
                notification.put("id", notificationId++);
                notification.put("title", String.format("Inventory value milestone: Total inventory value exceeded $%,.0f", totalValue));
                // Use current time for milestone (it's a current state)
                notification.put("time", getRelativeTime(now));
                notification.put("timestamp", now.atOffset(ZoneOffset.UTC).format(DateTimeFormatter.ISO_INSTANT));
                notification.put("type", "Information");
                notification.put("read", true);
                notification.put("iconType", "box");
                notification.put("iconColor", "purple");
                notifications.add(notification);
            }
        }

        // Sort by time (most recent first) - we'll sort by ID descending as a proxy
        notifications.sort((a, b) -> Integer.compare((Integer) b.get("id"), (Integer) a.get("id")));

        return notifications;
    }

    private String getRelativeTime(LocalDateTime time) {
        LocalDateTime now = LocalDateTime.now();
        long minutesAgo = ChronoUnit.MINUTES.between(time, now);
        long hoursAgo = ChronoUnit.HOURS.between(time, now);
        long daysAgo = ChronoUnit.DAYS.between(time, now);

        if (minutesAgo < 1) {
            return "Just now";
        } else if (minutesAgo < 60) {
            return minutesAgo + " minute" + (minutesAgo > 1 ? "s" : "") + " ago";
        } else if (hoursAgo < 24) {
            return hoursAgo + " hour" + (hoursAgo > 1 ? "s" : "") + " ago";
        } else if (daysAgo < 7) {
            return daysAgo + " day" + (daysAgo > 1 ? "s" : "") + " ago";
        } else {
            long weeksAgo = daysAgo / 7;
            return weeksAgo + " week" + (weeksAgo > 1 ? "s" : "") + " ago";
        }
    }
}

