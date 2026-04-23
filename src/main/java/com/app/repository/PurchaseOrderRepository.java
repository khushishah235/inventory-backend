package com.app.repository;

import com.app.model.PurchaseOrder;
import com.app.model.Supplier;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, Long> {

    // later we'll use this for Supplier page / tracking page
    List<PurchaseOrder> findBySupplier(Supplier supplier);

    List<PurchaseOrder> findBySupplierAndStatus(Supplier supplier, String status);
    
    // Find all purchase orders for a specific product with a specific status
    List<PurchaseOrder> findByProductNameAndStatusIgnoreCase(String productName, String status);
}
