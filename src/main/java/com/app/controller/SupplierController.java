package com.app.controller;

import com.app.annotation.RequiredRole;
import com.app.model.Supplier;
import com.app.service.SupplierService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/suppliers")
@CrossOrigin(origins = "http://localhost:5173")  // 👈 match your frontend port
public class SupplierController {

    // "http://localhost:9000/api/suppliers"

    private final SupplierService supplierService;

    public SupplierController(SupplierService supplierService) {
        this.supplierService = supplierService;
    }

    // GET all suppliers
    @GetMapping("/all-supplier")
    @RequiredRole({"ADMIN", "MANAGER", "SIMPLE_USER"})
    public List<Supplier> getSuppliers() {
        return supplierService.getAllSuppliers();
    }

    // GET one supplier
    @GetMapping("/{id}")
    @RequiredRole({"ADMIN", "MANAGER", "SIMPLE_USER"})
    public ResponseEntity<Supplier> getSupplier(@PathVariable Long id) {
        Supplier supplier = supplierService.getSupplierById(id);
        if (supplier == null) {
            throw new com.app.exception.ResourceNotFoundException("Supplier", id);
        }
        return ResponseEntity.ok(supplier);
    }

    // POST new supplier
    @PostMapping
    @RequiredRole({"ADMIN", "MANAGER"})
    public ResponseEntity<Supplier> addSupplier(@Valid @RequestBody Supplier supplier) {
        Supplier created = supplierService.createSupplier(supplier);
       return ResponseEntity.status(201).body(created);
    }

    // PUT update supplier
    @PutMapping("/{id}")
    @RequiredRole({"ADMIN", "MANAGER"})
    public ResponseEntity<Supplier> updateSupplier(
            @PathVariable Long id,
            @Valid @RequestBody Supplier supplier
    ) {
        Supplier updated = supplierService.updateSupplier(id, supplier);
        if (updated == null) {
            throw new com.app.exception.ResourceNotFoundException("Supplier", id);
        }
        return ResponseEntity.ok(updated);
    }

    // DELETE supplier
    @DeleteMapping("/{id}")
    @RequiredRole({"ADMIN"})
    public ResponseEntity<Void> deleteSupplier(@PathVariable Long id) {
        supplierService.deleteSupplier(id);
        return ResponseEntity.noContent().build();
    }
}
