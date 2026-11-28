package com.klu.product_service.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.klu.product_service.entity.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByVendorId(Long vendorId);
}