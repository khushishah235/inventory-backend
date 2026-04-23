package com.app.service;

import com.app.model.PurchaseOrder;
import com.app.model.Product;
import com.app.model.Supplier;
import com.app.repository.PurchaseOrderRepository;
import com.app.repository.ProductRepository;
import com.app.repository.SupplierRepository;
import org.hibernate.Hibernate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class PurchaseOrderService {

    private final PurchaseOrderRepository purchaseOrderRepository;
    private final SupplierRepository supplierRepository;
    private final ProductRepository productRepository;

    public PurchaseOrderService(PurchaseOrderRepository purchaseOrderRepository,
                                SupplierRepository supplierRepository,
                                ProductRepository productRepository) {
        this.purchaseOrderRepository = purchaseOrderRepository;
        this.supplierRepository = supplierRepository;
        this.productRepository = productRepository;
    }

    // ===================== GET ALL ==========================
    @Transactional(readOnly = true)
    public List<PurchaseOrder> getAll() {
        List<PurchaseOrder> list = purchaseOrderRepository.findAll();

        // 🔹 Auto-update tracking status for each PO
        for (PurchaseOrder po : list) {

            // ✅ Ensure createdAt is always set (for old rows without value)
            if (po.getCreatedAt() == null) {
                if (po.getOrderDate() != null) {
                    po.setCreatedAt(po.getOrderDate().atStartOfDay());
                } else {
                    po.setCreatedAt(LocalDateTime.now());
                }
            }

            po.setStatus(computeTrackingStatus(po));
        }
        
        // 🔹 Sync all DELIVERED POs to products (create products if they don't exist)
        syncDeliveredPOsToProducts();

        return list;
    }
    
    // ===================== SYNC DELIVERED POs TO PRODUCTS ==========================
    // This ensures all DELIVERED POs have corresponding products in inventory
    // Processes each unique product name to ensure all are created and stock is updated
    private void syncDeliveredPOsToProducts() {
        List<PurchaseOrder> deliveredPOs = purchaseOrderRepository.findAll().stream()
            .filter(po -> "DELIVERED".equalsIgnoreCase(po.getStatus()))
            .filter(po -> po.getProductName() != null && !po.getProductName().isEmpty())
            .collect(Collectors.toList());
        
        // Get unique product names to avoid processing duplicates
        Set<String> uniqueProductNames = deliveredPOs.stream()
            .map(PurchaseOrder::getProductName)
            .filter(name -> name != null && !name.trim().isEmpty())
            .collect(Collectors.toSet());
        
        // Process each unique product name
        // This ensures all products are created and stock is recalculated from all DELIVERED POs
        for (String productName : uniqueProductNames) {
            // Always call updateProductStock - it will create if doesn't exist, or update stock if exists
            updateProductStock(productName, null); // quantity parameter not used, calculated from all POs
        }
    }

    // ===================== GET BY ID ==========================
    @Transactional(readOnly = true)
    public Optional<PurchaseOrder> getById(Long id) {
        return purchaseOrderRepository.findById(id)
                .map(po -> {

                    // ✅ Same backfill logic for single fetch
                    if (po.getCreatedAt() == null) {
                        if (po.getOrderDate() != null) {
                            po.setCreatedAt(po.getOrderDate().atStartOfDay());
                        } else {
                            po.setCreatedAt(LocalDateTime.now());
                        }
                    }

                    po.setStatus(computeTrackingStatus(po));
                    return po;
                });
    }

    // ===================== CREATE ORDER ==========================
    @Transactional
    public PurchaseOrder createOrder(Long supplierId,
                                     LocalDate expectedDate,
                                     String status,
                                     BigDecimal totalAmount,
                                     String productName,
                                     Integer quantity,
                                     BigDecimal unitPrice) {

        Supplier supplier = supplierRepository.findById(supplierId)
                .orElseThrow(() -> new RuntimeException("Supplier not found with id " + supplierId));

        PurchaseOrder po = new PurchaseOrder();

        // 🔹 Capture exact timestamp at creation
        LocalDateTime now = LocalDateTime.now();

        po.setCreatedAt(now);               // Timestamp (YYYY-MM-DD HH:mm:ss)
        po.setOrderDate(now.toLocalDate()); // Date only (YYYY-MM-DD)

        po.setSupplier(supplier);
        po.setExpectedDate(expectedDate);
        po.setStatus(status != null ? status : "PENDING");
        po.setTotalAmount(totalAmount);

        // Product info
        po.setProductName(productName);
        po.setQuantity(quantity);
        po.setUnitPrice(unitPrice);

        return purchaseOrderRepository.save(po);
    }

    // ===================== UPDATE STATUS ==========================
    @Transactional
    public PurchaseOrder updateStatus(Long id, String status) {

        PurchaseOrder po = purchaseOrderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("PurchaseOrder not found with id " + id));

        // Check if status is changing to DELIVERED
        boolean isNewlyDelivered = "DELIVERED".equalsIgnoreCase(status) 
                && !"DELIVERED".equalsIgnoreCase(po.getStatus());

        po.setStatus(status);

        if ("DELIVERED".equalsIgnoreCase(status) && po.getDeliveredDate() == null) {
            po.setDeliveredDate(po.getExpectedDate() != null ? po.getExpectedDate() : LocalDate.now());
        }

        PurchaseOrder savedPO = purchaseOrderRepository.save(po);

        // Update product stock when PO is newly marked as DELIVERED
        if (isNewlyDelivered && po.getProductName() != null && po.getQuantity() != null && po.getQuantity() > 0) {
            updateProductStock(po.getProductName(), po.getQuantity());
        }

        return savedPO;
    }

    // ===================== UPDATE PRODUCT STOCK ==========================
    // Recalculate stock from all DELIVERED POs for this product to ensure consistency
    // If product doesn't exist, create it automatically
    private void updateProductStock(String productName, Integer quantity) {
        Optional<Product> productOpt = productRepository.findByName(productName);
        
        Product product;
        
        if (productOpt.isPresent()) {
            product = productOpt.get();
        } else {
            // Product doesn't exist - create it automatically from the PO
            // Find the most recent DELIVERED PO for this product to get details
            List<PurchaseOrder> deliveredPOs = purchaseOrderRepository.findByProductNameAndStatusIgnoreCase(
                productName, "DELIVERED");
            
            if (deliveredPOs.isEmpty()) {
                // No delivered PO found, can't create product
                return;
            }
            
            PurchaseOrder latestPO = deliveredPOs.get(0); // Get first one for reference
            
            // Create new product with default values
            product = new Product();
            product.setName(productName);
            
            // Generate SKU from category (similar to frontend logic)
            String category = "Home Goods"; // Default category
            // Try to infer category from product name or use default
            if (productName.toLowerCase().contains("camera") || 
                productName.toLowerCase().contains("laptop") ||
                productName.toLowerCase().contains("electronic")) {
                category = "Electronics";
            } else if (productName.toLowerCase().contains("chair") || 
                       productName.toLowerCase().contains("sofa") ||
                       productName.toLowerCase().contains("furniture")) {
                category = "Furniture";
            } else if (productName.toLowerCase().contains("sweater") ||
                       productName.toLowerCase().contains("shirt") ||
                       productName.toLowerCase().contains("clothing")) {
                category = "Clothing";
            } else if (productName.toLowerCase().contains("office") ||
                       productName.toLowerCase().contains("notebook")) {
                category = "Office Supplies";
            }
            
            product.setCategory(category);
            
            // Generate SKU based on category
            String skuPrefix = category.equals("Home Goods") ? "Home" :
                              category.equals("Electronics") ? "Elec" :
                              category.equals("Office Supplies") ? "Offc" :
                              category.equals("Clothing") ? "Clot" :
                              category.equals("Furniture") ? "Furn" : "Misc";
            
            // Find next available SKU number
            String baseSku = skuPrefix + "-";
            int skuNumber = 1;
            String sku = baseSku + String.format("%03d", skuNumber);
            while (productRepository.existsBySku(sku)) {
                skuNumber++;
                sku = baseSku + String.format("%03d", skuNumber);
            }
            product.setSku(sku);
            
            // Set price from PO if available, otherwise default
            product.setPrice(latestPO.getUnitPrice() != null ? 
                latestPO.getUnitPrice().doubleValue() : 0.0);
            
            // Set location based on category
            String location = category.equals("Home Goods") ? "Warehouse A Section 1" :
                             category.equals("Electronics") ? "Warehouse A Section 2" :
                             category.equals("Office Supplies") ? "Warehouse A Section 3" :
                             category.equals("Clothing") ? "Warehouse A Section 4" :
                             category.equals("Furniture") ? "Warehouse A Section 5" :
                             "Warehouse A Section 1";
            product.setLocation(location);
            
            product.setMinStock(0);
            product.setImageUrl("");
            product.setStock(0); // Will be updated below
        }
        
        // Get all DELIVERED purchase orders for this product
        List<PurchaseOrder> deliveredPOs = purchaseOrderRepository.findByProductNameAndStatusIgnoreCase(
            productName, "DELIVERED");
        
        // Calculate total stock from all DELIVERED POs
        int totalStockFromPOs = deliveredPOs.stream()
            .filter(po -> po.getQuantity() != null)
            .mapToInt(PurchaseOrder::getQuantity)
            .sum();
        
        // Set stock to the sum of all DELIVERED quantities
        product.setStock(totalStockFromPOs);
        productRepository.save(product);
    }

    // ===================== UPDATE APPROVAL STATUS ==========================
    @Transactional
    public PurchaseOrder updateApprovalStatus(Long id, String approvalStatus) {
        PurchaseOrder po = purchaseOrderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("PurchaseOrder not found with id " + id));

        po.setApprovalStatus(approvalStatus);
        return purchaseOrderRepository.save(po);
    }

    // ===================== UPDATE DATES ==========================
    @Transactional
    public PurchaseOrder updateDates(Long id, LocalDate orderDate, LocalDateTime createdAt) {

        PurchaseOrder po = purchaseOrderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("PurchaseOrder not found with id " + id));

        if (createdAt != null) {
            po.setCreatedAt(createdAt);
            // If orderDate is not provided but createdAt is, use date from createdAt
            if (orderDate != null) {
                po.setOrderDate(orderDate);
            } else {
                po.setOrderDate(createdAt.toLocalDate());
            }
        } else if (orderDate != null) {
            // If only orderDate is provided, use it and set createdAt to start of that day
            po.setOrderDate(orderDate);
            po.setCreatedAt(orderDate.atStartOfDay());
        }

        return purchaseOrderRepository.save(po);
    }

    // ===================== DELETE ALL ==========================
    @Transactional
    public void deleteAll() {
        purchaseOrderRepository.deleteAll();
    }

    // ===================== BULK UPDATE ALL POs ==========================
    @Transactional
    public List<PurchaseOrder> updateAllPOsToDeliveredWithDate() {
        List<PurchaseOrder> allPOs = purchaseOrderRepository.findAll();
        
        // Set date to November 5, 2025
        LocalDate targetDate = LocalDate.of(2025, 11, 5);
        LocalDateTime targetDateTime = LocalDateTime.of(2025, 11, 5, 12, 0, 0); // Nov 5, 2025 at 12:00 PM
        
        for (PurchaseOrder po : allPOs) {
            // Check if this PO is newly being marked as DELIVERED
            boolean isNewlyDelivered = !"DELIVERED".equalsIgnoreCase(po.getStatus());
            
            po.setStatus("DELIVERED");
            po.setOrderDate(targetDate);
            po.setCreatedAt(targetDateTime);
            // Set delivered date to today or keep existing
            if (po.getDeliveredDate() == null) {
                po.setDeliveredDate(po.getExpectedDate() != null ? po.getExpectedDate() : LocalDate.now());
            }
            
            // Update product stock if newly delivered
            if (isNewlyDelivered && po.getProductName() != null && po.getQuantity() != null && po.getQuantity() > 0) {
                updateProductStock(po.getProductName(), po.getQuantity());
            }
        }
        
        return purchaseOrderRepository.saveAll(allPOs);
    }

    // ============================================================
    // 🔹 STATUS LOGIC BASED ON NUMBER OF DAYS SINCE ORDER CREATED
    // ============================================================
    private String computeTrackingStatus(PurchaseOrder po) {

        LocalDate orderDate = po.getOrderDate();

        // 🔥 EXTRA FIX so SupplierTracking always has a valid date for status logic
        // If orderDate is missing, fall back to createdAt
        if (orderDate == null && po.getCreatedAt() != null) {
            orderDate = po.getCreatedAt().toLocalDate();
        }

        if (orderDate == null) {
            return po.getStatus(); // Fallback to whatever is stored
        }

        long days = ChronoUnit.DAYS.between(orderDate, LocalDate.now());

        if (days <= 0) {
            return "ORDERED";
        } else if (days >= 1 && days <= 4) {
            return "IN_TRANSIT";
        } else {
            return "DELIVERED";
        }
    }
}
