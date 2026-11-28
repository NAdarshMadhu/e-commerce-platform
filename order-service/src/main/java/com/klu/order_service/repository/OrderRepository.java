package com.klu.order_service.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.klu.order_service.entity.Order;

public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByCustomerName(String customerName);

    List<Order> findByVendorId(Long vendorId);

}