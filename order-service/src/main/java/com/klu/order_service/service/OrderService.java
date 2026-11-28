package com.klu.order_service.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.klu.order_service.client.ProductClient;
import com.klu.order_service.client.VendorClient;
import com.klu.order_service.dto.ProductResponse;
import com.klu.order_service.dto.VendorResponse;
import com.klu.order_service.entity.Order;
import com.klu.order_service.repository.OrderRepository;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final VendorClient vendorClient;
    private final ProductClient productClient;

    public OrderService(
            OrderRepository orderRepository,
            VendorClient vendorClient,
            ProductClient productClient) {

        this.orderRepository = orderRepository;
        this.vendorClient = vendorClient;
        this.productClient = productClient;
    }

    public Order placeOrder(Order order) {

        // Check vendor
        VendorResponse vendor =
                vendorClient.getVendorById(order.getVendorId());

        if (vendor == null) {
            throw new RuntimeException("Vendor not found");
        }

        // Check product
        ProductResponse product =
                productClient.getProductById(order.getProductId());

        if (product == null) {
            throw new RuntimeException("Product not found");
        }

        // Verify product belongs to vendor
        if (!product.getVendorId().equals(order.getVendorId())) {
            throw new RuntimeException(
                    "Product does not belong to this vendor");
        }

        // Default order status
        if (order.getStatus() == null ||
            order.getStatus().isBlank()) {

            order.setStatus("PLACED");
        }

        return orderRepository.save(order);
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    public Order getOrderById(Long id) {
        return orderRepository.findById(id).orElse(null);
    }

    public List<Order> getOrdersByCustomer(String customerName) {
        return orderRepository.findByCustomerName(customerName);
    }

    public List<Order> getOrdersByVendor(Long vendorId) {
        return orderRepository.findByVendorId(vendorId);
    }

    public Order updateStatus(Long id, String status) {

        Order order = orderRepository.findById(id).orElse(null);

        if (order == null) {
            return null;
        }

        order.setStatus(status);

        return orderRepository.save(order);
    }
}