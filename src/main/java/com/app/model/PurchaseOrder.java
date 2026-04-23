package com.app.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "purchase_orders")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class PurchaseOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Link to Supplier
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id", nullable = false)
    // Prevent infinite recursion when returning Supplier inside PurchaseOrder JSON
    @JsonIgnoreProperties({"purchaseOrders"})
    private Supplier supplier;

    // When admin created the PO (DATE only, used for your status logic)
    @Column(name = "order_date")
    private LocalDate orderDate;

    // Exact timestamp when PO was created
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    // Expected delivery date
    @Column(name = "expected_date")
    private LocalDate expectedDate;

    // Actual delivered date (null until completed)
    @Column(name = "delivered_date")
    private LocalDate deliveredDate;

    // ORDERED, IN_TRANSIT, DELIVERED, CANCELLED, etc.
    @Column(name = "status", length = 30)
    private String status;

    // Approval status: PENDING, APPROVED, REJECTED
    @Column(name = "approval_status", length = 20)
    private String approvalStatus;

    // Total PO amount
    @Column(name = "total_amount", precision = 15, scale = 2)
    private BigDecimal totalAmount;

    // Product details for the PO
    @Column(name = "product_name")
    private String productName;

    @Column(name = "quantity")
    private Integer quantity;

    @Column(name = "unit_price", precision = 15, scale = 2)
    private BigDecimal unitPrice;

    public PurchaseOrder() {}

    // ======== Lifecycle hook (auto set dates on insert) ========
    @PrePersist
    public void prePersist() {
        LocalDateTime now = LocalDateTime.now();
        if (this.createdAt == null) {
            this.createdAt = now;
        }
        if (this.orderDate == null) {
            this.orderDate = now.toLocalDate();
        }
        // Default approval status to PENDING if not set
        if (this.approvalStatus == null) {
            this.approvalStatus = "PENDING";
        }
    }

    // ========= Getters & Setters ===========

    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }

    public Supplier getSupplier() {
        return supplier;
    }
    public void setSupplier(Supplier supplier) {
        this.supplier = supplier;
    }

    public LocalDate getOrderDate() {
        return orderDate;
    }
    public void setOrderDate(LocalDate orderDate) {
        this.orderDate = orderDate;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDate getExpectedDate() {
        return expectedDate;
    }
    public void setExpectedDate(LocalDate expectedDate) {
        this.expectedDate = expectedDate;
    }

    public LocalDate getDeliveredDate() {
        return deliveredDate;
    }
    public void setDeliveredDate(LocalDate deliveredDate) {
        this.deliveredDate = deliveredDate;
    }

    public String getStatus() {
        return status;
    }
    public void setStatus(String status) {
        this.status = status;
    }

    public String getApprovalStatus() {
        return approvalStatus;
    }
    public void setApprovalStatus(String approvalStatus) {
        this.approvalStatus = approvalStatus;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }
    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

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
