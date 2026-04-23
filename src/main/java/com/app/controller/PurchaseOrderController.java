package com.app.controller;

import com.app.model.PurchaseOrder;
import com.app.service.PurchaseOrderService;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/purchase-orders")
@CrossOrigin(origins = "*")
public class PurchaseOrderController {

    private final PurchaseOrderService purchaseOrderService;

    public PurchaseOrderController(PurchaseOrderService purchaseOrderService) {
        this.purchaseOrderService = purchaseOrderService;
    }

    /**
     * DTO used to receive data from the frontend.
     * Frontend sends: supplierId, expectedDate (yyyy-MM-dd), status, totalAmount, (optional orderDate)
     */
    public static class PurchaseOrderRequest {
        @NotNull(message = "Supplier ID is required")
        @Positive(message = "Supplier ID must be positive")
        private Long supplierId;
        
        private String orderDate;      // optional, yyyy-MM-dd (currently ignored, backend uses LocalDate.now)
        
        @NotBlank(message = "Expected date is required")
        @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2}$", message = "Expected date must be in format yyyy-MM-dd")
        private String expectedDate;   // required, yyyy-MM-dd
        
        @Pattern(regexp = "^(PENDING|ORDERED|IN_TRANSIT|DELIVERED)$", 
                 message = "Status must be one of: PENDING, ORDERED, IN_TRANSIT, DELIVERED")
        private String status;         // PENDING / ORDERED / IN_TRANSIT / DELIVERED
        
        @NotNull(message = "Total amount is required")
        @DecimalMin(value = "0.01", message = "Total amount must be greater than 0")
        private BigDecimal totalAmount;

        // NEW FIELDS for product details
        @Size(max = 255, message = "Product name must not exceed 255 characters")
        private String productName;
        
        @Min(value = 1, message = "Quantity must be at least 1")
        private Integer quantity;
        
        @DecimalMin(value = "0.01", message = "Unit price must be greater than 0")
        private BigDecimal unitPrice;

        public Long getSupplierId() {
            return supplierId;
        }

        public void setSupplierId(Long supplierId) {
            this.supplierId = supplierId;
        }

        public String getOrderDate() {
            return orderDate;
        }

        public void setOrderDate(String orderDate) {
            this.orderDate = orderDate;
        }

        public String getExpectedDate() {
            return expectedDate;
        }

        public void setExpectedDate(String expectedDate) {
            this.expectedDate = expectedDate;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public BigDecimal getTotalAmount() {
            return totalAmount;
        }

        public void setTotalAmount(BigDecimal totalAmount) {
            this.totalAmount = totalAmount;
        }

        // NEW getters/setters
        public String getProductName() {
            return productName;
        }

        public void setProductName(String productName) {
            this.productName = productName;
        }

        public Integer getQuantity() {
            return quantity;
        }

        public void setQuantity(Integer quantity) {
            this.quantity = quantity;
        }

        public BigDecimal getUnitPrice() {
            return unitPrice;
        }

        public void setUnitPrice(BigDecimal unitPrice) {
            this.unitPrice = unitPrice;
        }
    }

    /**
     * Small DTO for updating only the status from frontend:
     * { "status": "DELIVERED" }
     */
    public static class StatusUpdateRequest {
        @NotBlank(message = "Status is required")
        @Pattern(regexp = "^(PENDING|ORDERED|IN_TRANSIT|DELIVERED|APPROVED|REJECTED)$", 
                 message = "Status must be one of: PENDING, ORDERED, IN_TRANSIT, DELIVERED, APPROVED, REJECTED")
        private String status;

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }
    }

    /**
     * DTO for updating PO Created Date and Time
     */
    public static class DateUpdateRequest {
        @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2}$", message = "Order date must be in format yyyy-MM-dd")
        private String orderDate;      // yyyy-MM-dd
        
        @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}$", 
                 message = "Created at must be in format yyyy-MM-ddTHH:mm:ss")
        private String createdAt;     // yyyy-MM-ddTHH:mm:ss

        public String getOrderDate() {
            return orderDate;
        }

        public void setOrderDate(String orderDate) {
            this.orderDate = orderDate;
        }

        public String getCreatedAt() {
            return createdAt;
        }

        public void setCreatedAt(String createdAt) {
            this.createdAt = createdAt;
        }
    }

    // ========= CREATE PO (from DTO) =========
    @PostMapping
    public PurchaseOrder createPO(@Valid @RequestBody PurchaseOrderRequest req) {
        // Parse expectedDate safely as LocalDate (yyyy-MM-dd)
        LocalDate expectedDate = LocalDate.parse(req.getExpectedDate());
        
        // Validate that expected date is not in the past
        if (expectedDate.isBefore(LocalDate.now())) {
            throw new com.app.exception.BadRequestException("Expected date cannot be in the past");
        }

        String status = (req.getStatus() != null && !req.getStatus().isEmpty())
                ? req.getStatus()
                : "PENDING";

        BigDecimal total = (req.getTotalAmount() != null)
                ? req.getTotalAmount()
                : BigDecimal.ZERO;

        // Service handles: finding supplier, setting orderDate = today, saving PO
        return purchaseOrderService.createOrder(
                req.getSupplierId(),
                expectedDate,
                status,
                total,
                req.getProductName(),
                req.getQuantity(),
                req.getUnitPrice()
        );
    }

    // ========= LIST ALL PO =========
    @GetMapping
    public List<PurchaseOrder> getAllPO() {
        return purchaseOrderService.getAll();
    }

    // ========= GET PO BY ID =========
    @GetMapping("/{id}")
    public PurchaseOrder getPO(@PathVariable Long id) {
        return purchaseOrderService.getById(id)
                .orElseThrow(() -> new com.app.exception.ResourceNotFoundException("Purchase Order", id));
    }

    // ========= UPDATE PO STATUS =========
    // Frontend should send JSON: { "status": "DELIVERED" }
    @PutMapping("/{id}/status")
    public PurchaseOrder updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody StatusUpdateRequest request) {
        return purchaseOrderService.updateStatus(id, request.getStatus());
    }

    // ========= UPDATE PO APPROVAL STATUS =========
    // Frontend should send JSON: { "status": "APPROVED" or "REJECTED" }
    @PutMapping("/{id}/approval")
    public PurchaseOrder updateApprovalStatus(
            @PathVariable Long id,
            @Valid @RequestBody StatusUpdateRequest request) {
        String approvalStatus = request.getStatus();
        // Additional validation: approval status must be APPROVED or REJECTED
        if (!approvalStatus.equals("APPROVED") && !approvalStatus.equals("REJECTED")) {
            throw new com.app.exception.BadRequestException("Approval status must be 'APPROVED' or 'REJECTED'");
        }
        return purchaseOrderService.updateApprovalStatus(id, approvalStatus);
    }

    // ========= UPDATE PO DATES =========
    // Frontend should send JSON: { "orderDate": "2025-01-15", "createdAt": "2025-01-15T14:30:00" }
    @PutMapping("/{id}/dates")
    public PurchaseOrder updateDates(
            @PathVariable Long id,
            @Valid @RequestBody DateUpdateRequest request) {

        LocalDate orderDate = null;
        if (request.getOrderDate() != null && !request.getOrderDate().isEmpty()) {
            try {
                orderDate = LocalDate.parse(request.getOrderDate());
            } catch (Exception e) {
                throw new com.app.exception.BadRequestException("Invalid orderDate format. Expected: yyyy-MM-dd");
            }
        }

        LocalDateTime createdAt = null;
        if (request.getCreatedAt() != null && !request.getCreatedAt().isEmpty()) {
            try {
                createdAt = LocalDateTime.parse(request.getCreatedAt());
            } catch (Exception e) {
                throw new com.app.exception.BadRequestException("Invalid createdAt format. Expected: yyyy-MM-ddTHH:mm:ss");
            }
        }

        if (orderDate == null && createdAt == null) {
            throw new com.app.exception.BadRequestException("At least one of orderDate or createdAt must be provided");
        }

        return purchaseOrderService.updateDates(id, orderDate, createdAt);
    }

    // ========= DELETE ALL POs =========
    @DeleteMapping
    public void deleteAllPOs() {
        purchaseOrderService.deleteAll();
    }

    // ========= BULK UPDATE ALL POs TO DELIVERED WITH NOV 5, 2025 DATE =========
    @PutMapping("/bulk-update-delivered")
    public List<PurchaseOrder> bulkUpdateAllPOsToDelivered() {
        return purchaseOrderService.updateAllPOsToDeliveredWithDate();
    }
}
