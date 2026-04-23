package com.app.service;

import com.app.exception.DuplicateSkuException;
import com.app.model.Product;
import com.app.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepo;

    public ProductService(ProductRepository productRepo) {
        this.productRepo = productRepo;
    }

    // Get all products
    @Transactional(readOnly = true)
    public List<Product> getAllProducts() {
        return productRepo.findAll();
    }

    // Create product
    @Transactional
    public Product addProduct(Product product) {

        // Check SKU duplicates
        if (productRepo.existsBySku(product.getSku())) {
            // use our custom exception so frontend gets a clean 400 error
            throw new DuplicateSkuException("SKU already exists");
        }

        // Set defaults to avoid null-related 500 errors
        if (product.getMinStock() == null) {
            product.setMinStock(0);
        }
        if (product.getLocation() == null) {
            product.setLocation("N/A");
        }
        if (product.getImageUrl() == null) {
            product.setImageUrl("");
        }

        return productRepo.save(product);
    }

    // Update product
    @Transactional
    public Product updateProduct(Long id, Product updated) {

        Product existing = productRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        existing.setName(updated.getName());
        existing.setSku(updated.getSku());
        existing.setCategory(updated.getCategory());
        existing.setPrice(updated.getPrice());
        existing.setStock(updated.getStock());

        // Protect against null fields
        existing.setMinStock(
                updated.getMinStock() != null ? updated.getMinStock() : 0
        );
        existing.setLocation(
                updated.getLocation() != null ? updated.getLocation() : "N/A"
        );
        existing.setImageUrl(
                updated.getImageUrl() != null ? updated.getImageUrl() : ""
        );

        return productRepo.save(existing);
    }

    // Delete product
    @Transactional
    public void deleteProduct(Long id) {
        productRepo.deleteById(id);
    }

    // Delete all products
    @Transactional
    public void deleteAllProducts() {
        productRepo.deleteAll();
    }
}
