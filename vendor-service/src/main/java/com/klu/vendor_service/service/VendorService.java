package com.klu.vendor_service.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.klu.vendor_service.entity.Vendor;
import com.klu.vendor_service.repository.VendorRepository;

@Service
public class VendorService {

    private final VendorRepository vendorRepository;

    public VendorService(VendorRepository vendorRepository) {
        this.vendorRepository = vendorRepository;
    }

    public Vendor createVendor(Vendor vendor) {
        return vendorRepository.save(vendor);
    }

    public List<Vendor> getAllVendors() {
        return vendorRepository.findAll();
    }

    public Vendor getVendorById(Long id) {
        return vendorRepository.findById(id).orElse(null);
    }

    public Vendor updateVendor(Long id, Vendor vendor) {

        Vendor existingVendor = vendorRepository.findById(id).orElse(null);

        if (existingVendor != null) {
            existingVendor.setName(vendor.getName());
            existingVendor.setEmail(vendor.getEmail());
            existingVendor.setPhone(vendor.getPhone());
            existingVendor.setBusinessName(vendor.getBusinessName());
            existingVendor.setStatus(vendor.getStatus());

            return vendorRepository.save(existingVendor);
        }

        return null;
    }

    public void deleteVendor(Long id) {
        vendorRepository.deleteById(id);
    }
}