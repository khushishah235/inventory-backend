package com.app.repository;

import com.app.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    boolean existsBySku(String sku);   // 👈 add this line
    
    Optional<Product> findByName(String name);  // Find product by name
}
