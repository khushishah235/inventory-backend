package com.app.repository;

import com.app.model.Supplier;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface SupplierRepository extends JpaRepository<Supplier, Long> {
    @Query("SELECT DISTINCT s FROM Supplier s LEFT JOIN FETCH s.purchaseOrders")
    List<Supplier> fetchAllSuppliers();
}
