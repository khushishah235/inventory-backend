package com.app.controller;

import com.app.annotation.RequiredRole;
import com.app.model.Product;
import com.app.repository.ProductRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/products")
@CrossOrigin(origins = "http://localhost:5173") // change if your frontend runs on another port
public class ProductController {

    private final ProductRepository productRepository;

    public ProductController(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    // GET /api/products/with-image  -> used by your frontend to list products (with imageUrl field)
    // ✅ ALL ROLES CAN VIEW
    @GetMapping("/with-image")
    @RequiredRole({"ADMIN", "MANAGER", "SIMPLE_USER"})
    public List<Product> getAllWithImage() {
        return productRepository.findAll();
    }

    // (Optional but useful) GET /api/products
    // ✅ ALL ROLES CAN VIEW
    @GetMapping
    @RequiredRole({"ADMIN", "MANAGER", "SIMPLE_USER"})
    public List<Product> getAll() {
        return productRepository.findAll();
    }

    // (Optional) GET /api/products/{id}
    // ✅ ALL ROLES CAN VIEW
    @GetMapping("/{id}")
    @RequiredRole({"ADMIN", "MANAGER", "SIMPLE_USER"})
    public ResponseEntity<Product> getOne(@PathVariable Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new com.app.exception.ResourceNotFoundException("Product", id));
        return ResponseEntity.ok(product);
    }

    // POST /api/products  -> create new product
    // ✅ ONLY ADMIN AND MANAGER CAN CREATE
    @PostMapping
    @RequiredRole({"ADMIN", "MANAGER"})
    public ResponseEntity<Product> createProduct(@Valid @RequestBody Product product) {
        Product saved = productRepository.save(product);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // ✅ PUT /api/products/{id}  -> update existing product (used by "Update Product" button)
    // ✅ ONLY ADMIN AND MANAGER CAN UPDATE
    @PutMapping("/{id}")
    @RequiredRole({"ADMIN", "MANAGER"})
    public ResponseEntity<Product> updateProduct(@PathVariable Long id,
                                                 @Valid @RequestBody Product product) {
        if (!productRepository.existsById(id)) {
            throw new com.app.exception.ResourceNotFoundException("Product", id);
        }

        // Make sure the entity we save has the correct id
        product.setId(id);
        Product updated = productRepository.save(product);
        return ResponseEntity.ok(updated);
    }

    // DELETE /api/products/clear-all - Delete all products
    // ✅ ONLY ADMIN CAN DELETE ALL
    @DeleteMapping("/clear-all")
    @RequiredRole({"ADMIN"})
    public ResponseEntity<Void> deleteAllProducts() {
        productRepository.deleteAll();
        return ResponseEntity.noContent().build();
    }

    // DELETE /api/products/{id}
    // ✅ ONLY ADMIN AND MANAGER CAN DELETE
    @DeleteMapping("/{id}")
    @RequiredRole({"ADMIN", "MANAGER"})
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        if (!productRepository.existsById(id)) {
            throw new com.app.exception.ResourceNotFoundException("Product", id);
        }
        productRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
