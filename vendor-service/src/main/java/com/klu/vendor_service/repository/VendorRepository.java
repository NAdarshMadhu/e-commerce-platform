package com.klu.vendor_service.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.klu.vendor_service.entity.Vendor;

public interface VendorRepository extends JpaRepository<Vendor, Long> {

}