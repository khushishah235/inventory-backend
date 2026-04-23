package com.app.service;

import com.app.model.Supplier;
import com.app.repository.SupplierRepository;
import org.hibernate.Hibernate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SupplierService {

    private final SupplierRepository supplierRepository;

    public SupplierService(SupplierRepository supplierRepository) {
        this.supplierRepository = supplierRepository;
    }

    @Transactional(readOnly = true)
    public List<Supplier> getAllSuppliers() {
        List<Supplier> result = supplierRepository.fetchAllSuppliers();
        // Initialize lazy collections within transaction before serialization
        for (Supplier supplier : result) {
            Hibernate.initialize(supplier.getPurchaseOrders());
        }
        return result;
    }

    @Transactional(readOnly = true)
    public Supplier getSupplierById(Long id) {
        Supplier supplier = supplierRepository.findById(id).orElse(null);
        if (supplier != null) {
            // Initialize lazy collections within transaction
            Hibernate.initialize(supplier.getPurchaseOrders());
        }
        return supplier;
    }

    @Transactional
    public Supplier createSupplier(Supplier supplier) {
        // if frontend doesn’t send ratings yet, you can set defaults here
        if (supplier.getRating() == null) {
            supplier.setRating(4.5);
        }
        if (supplier.getReliability() == null) {
            supplier.setReliability(90);
        }
        if (supplier.getOnTimeDelivery() == null) {
            supplier.setOnTimeDelivery(92);
        }
        if (supplier.getQualityScore() == null) {
            supplier.setQualityScore("A");
        }
        return supplierRepository.save(supplier);
    }

    @Transactional
    public Supplier updateSupplier(Long id, Supplier updated) {
        return supplierRepository.findById(id)
                .map(existing -> {
                    existing.setName(updated.getName());
                    existing.setContact(updated.getContact());
                    existing.setEmail(updated.getEmail());
                    existing.setPhone(updated.getPhone());
                    existing.setAddress(updated.getAddress());
                    existing.setRating(updated.getRating());
                    existing.setReliability(updated.getReliability());
                    existing.setOnTimeDelivery(updated.getOnTimeDelivery());
                    existing.setQualityScore(updated.getQualityScore());
                    return supplierRepository.save(existing);
                })
                .orElse(null);
    }

    @Transactional
    public void deleteSupplier(Long id) {
        supplierRepository.deleteById(id);
    }
}
